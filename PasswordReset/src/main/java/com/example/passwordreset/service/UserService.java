package com.example.passwordreset.service;

import com.example.passwordreset.Repository.UserRepo;
import com.example.passwordreset.dto.*;
import com.example.passwordreset.exception.*;
import com.example.passwordreset.model.User;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;

@Service
public class UserService {

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private EmailService emailService;

    @Autowired
    private JWTService jwtService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private BlackList blackList;

    private static final SecureRandom random = new SecureRandom();


    public static final String EMAIL_OTP_PREFIX = "EMAIL_OTP:";
    public static final String RESET_OTP_PREFIX = "RESET_OTP:";

    public static String generateOTP() {
        int Otp = 100000 + random.nextInt(900000);
        return String.valueOf(Otp);
    }

    public ResponseEntity<?> RegisterUser(RegisterUser registerUser) {

        if (userRepo.existsByEmail(registerUser.getEmail())) {
            throw new EmailAlreadyExistsException("Email Already Exists");
        }

        User user = new User();
        user.setUsername(registerUser.getUsername());
        user.setEmail(registerUser.getEmail());
        user.setPassword(passwordEncoder.encode(registerUser.getPassword()));
        user.setEnabled(false);

        userRepo.save(user);

        String otp = generateOTP();

        redisTemplate.opsForValue().set(
                EMAIL_OTP_PREFIX + registerUser.getEmail(),
                otp,
                Duration.ofMinutes(5));

        emailService.sendEmail(
                user.getEmail(),
                "Email Verification",
                """
                    Hello %s,
        
                    Your OTP is: %s
        
                    This OTP is valid for 5 minutes.
                """
                        .formatted(user.getUsername(), otp));

        return ResponseEntity.ok(new ApiResponse(true, "User Registered Successfully"));
    }

    public ResponseEntity<?> verifyOTP(VerifyOTP verifyOTP) {

        String key = EMAIL_OTP_PREFIX + verifyOTP.getEmail();

        System.out.println("Key : "+key);

        Object storedOtp = redisTemplate.opsForValue().get(key);

        if (storedOtp == null) {
            throw new InvalidOtpException("OTP Expired");
        }

        if (!storedOtp.toString().equals(verifyOTP.getOtp())) {
            throw new InvalidOtpException("Invalid OTP");
        }

        User user = userRepo.findByEmail(verifyOTP.getEmail());

        if (user == null) {
            throw new UserNotFoundException("User not found");
        }

        user.setEnabled(true);
        userRepo.save(user);

        redisTemplate.delete(key);

        emailService.sendEmail(
                user.getEmail(),
                "Account Verified",
                """
                Hello %s,
    
                Congratulations! Your account has been verified successfully.
    
                Thank you for choosing us.
                """
                        .formatted(user.getUsername()));

        return ResponseEntity.ok(new ApiResponse(true, "Account Verified Successfully"));
    }

    public ResponseEntity<?> login(LoginRequest request) {
        User user1 = userRepo.findByEmail(request.getEmail());
        if (user1 == null) {
            throw new UserNotFoundException("User not found");
        }

        if (!user1.isEnabled()) {
            throw new EmailAlreadyExistsException("Verify Your email");
        }

        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        String refreshToken = null;
        String token = null;
        if (authentication.isAuthenticated()) {

            token = jwtService.generateToken(request.getEmail());
            refreshToken = jwtService.generateRefreshToken(request.getEmail());

            redisService.saveRefreshToken(user1.getEmail(), refreshToken);

            return ResponseEntity.status(HttpStatus.ACCEPTED).body("Authentication successful." + token);
        }

        return ResponseEntity.ok(new LoginResponse(true, "Login Successfully", token, refreshToken));
    }


    public ResponseEntity<?> logout(HttpServletRequest request,Authentication  authentication){

        String authHeader = request.getHeader("Authorization");

        if(authHeader == null || !authHeader.startsWith("Bearer ")){
            throw new InvalidTokenException("Invalid Token.");
        }

        String token = authHeader.substring(7);

        blackList.blackList(token);

        String email = jwtService.extractUsername(token);

        redisService.deleteRefreshToken(email);

        return ResponseEntity.ok(new ApiResponse(true, "Logout Successfully"));
    }

    public ResponseEntity<?> forgotPassword(ForgotPasswordRequest forgotPasswordRequest){
        User user = userRepo.findByEmail(forgotPasswordRequest.getEmail());

        if(user == null){
            throw new  UserNotFoundException("User not found");
        }

        String otp = generateOTP();

        redisTemplate.opsForValue().set(RESET_OTP_PREFIX + user.getEmail(),otp,Duration.ofMinutes(5));

        emailService.sendEmail(
                user.getEmail(),
                "Forgot Password OTP",
                """
                Hello %s,
        
                Your password reset OTP is:
        
                %s
        
                This OTP expires in 5 minutes.
                """
                        .formatted(user.getUsername(), otp)
        );

        return ResponseEntity.ok(new  ApiResponse(true, "Verification code send email successfully"));
    }

    public ResponseEntity<?> resetPassword(ResetPassword resetPassword){
        User user = userRepo.findByEmail(resetPassword.getEmail());

        if(user == null){
            throw new UserNotFoundException("User Not found.");
        }

        if(!resetPassword.getEmail().equals(user.getEmail())){
            throw new EmailAlreadyExistsException("Invalid Email");
        }

        if (!resetPassword.getNewPassword().equals(resetPassword.getConfirmPassword())) {
            throw new PasswordMismatchException("Password mismatch");
        }

        String key = RESET_OTP_PREFIX + resetPassword.getEmail();

        System.out.println("Key : "+key);

        Object storedOtp = redisTemplate.opsForValue().get(key);

        if (storedOtp == null) {
            throw new InvalidOtpException("OTP Expired");
        }

        if (!storedOtp.toString().equals(resetPassword.getOtp())) {
            throw new InvalidOtpException("Invalid OTP");
        }

        if (passwordEncoder.matches(resetPassword.getNewPassword(), user.getPassword())) {
            throw new  PasswordMismatchException("New password cannot be the same as the current password");
        }

        user.setPassword(
                passwordEncoder.encode(resetPassword.getNewPassword())
        );

        userRepo.save(user);
        redisTemplate.delete(key);

        return ResponseEntity.ok(new ApiResponse(true, "Password Reset Successfully"));
    }

}
