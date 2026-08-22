package com.example.passwordreset2.service;

import com.example.passwordreset2.dto.APIResponse;
import com.example.passwordreset2.dto.LoginRequest;
import com.example.passwordreset2.dto.RegisterUser;
import com.example.passwordreset2.dto.VerifyOTP;
import com.example.passwordreset2.exception.InvalidEmailException;
import com.example.passwordreset2.exception.InvalidOTPException;
import com.example.passwordreset2.exception.UserNotFoundException;
import com.example.passwordreset2.model.User;
import com.example.passwordreset2.repository.UserJpa;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class UserService {

    @Autowired
    private UserJpa userJpaRepository;

    @Autowired
    private RedisTemplate redisTemplate;

    @Autowired
    private PasswordEncoder  passwordEncoder;

    @Autowired
    private JWTService  jwtService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private EmailService emailService;

    @Autowired
    private BlackList blackList;

    private static final String EMAIL_OTP_PREFIX = "EMAIL_OTP";
    private static final String RESET_OTP_PREFIX = "RESET_OTP";

    private static final String OTP_SEND_LIMIT_PREFIX = "OTP_SEND_LIMIT_";
    private static final String OTP_VERIFY_LIMIT_PREFIX = "OTP_VERIFY_LIMIT_";
    private static final String OTP_COOLDOWN_LIMIT_PREFIX = "OTP_COOLDOWN_LIMIT_";
    private static final String TOKEN_BUCKET_PREFIX = "TOKEN_BUCKET";

    private static final String LOGIN_ATTEMPTS = "LOGIN_ATTEMPTS :";

    private static final int BUCKET_CAPACITY = 3;

    private static final int MAX_OTP_SENDS = 3;
    private static final int MAX_OTP_VERIFY_ATTEMPTS = 5;
    private static final int MAX_LOGIN_ATTEMPTS = 5;

    private static final Duration OTP_SEND_WINDOW = Duration.ofMinutes(10);
    private static final Duration OTP_VERIFY_WINDOW = Duration.ofMinutes(10);
    private static final Duration OTP_COOLDOWN = Duration.ofSeconds(60);
    private static final Duration OTP_EXPIRATION = Duration.ofMinutes(5);
    private static final Duration WINDOW = Duration.ofMinutes(10);

    private static final SecureRandom  random = new SecureRandom();

    public String generateOTP() {
        int otp = 100000 + random.nextInt(900000);
        return String.valueOf(otp);
    }

//    private void check

    private void checkLoginAttempts(String email) {

        String key = LOGIN_ATTEMPTS + email;

        long now = System.currentTimeMillis();
        long windowStart = now - WINDOW.toMillis();

        redisTemplate.opsForZSet()
                .removeRangeByScore(key, 0, windowStart);

        Long count = redisTemplate.opsForZSet().zCard(key);

        System.out.println("Current failed attempts: " + count);

        if (count != null && count >= MAX_LOGIN_ATTEMPTS) {
            throw new RuntimeException("Too many login attempts");
        }
    }

    private void recordFailedLogined(String email) {

        String key = LOGIN_ATTEMPTS + email;

        long now = System.currentTimeMillis();

        redisTemplate.opsForZSet()
                .add(
                        key,
                        UUID.randomUUID().toString(),
                        now
                );

        redisTemplate.expire(key, WINDOW);
    }

    private void checkOtpSendLimit(String email){

        String key = OTP_SEND_LIMIT_PREFIX + email;

        Long count = redisTemplate.opsForValue().increment(key);

        System.out.println("Key : "+key);
        System.out.println("Current failed attempts: " + count);

        if(count != null && count == 1){
            redisTemplate.expire(key, OTP_SEND_WINDOW);
        }

        if(count != null && count > MAX_OTP_SENDS){
            throw new RuntimeException("Too Many requests please try again");
        }
    }

    private void checkOtpCooldown(String email){

        String key = OTP_COOLDOWN_LIMIT_PREFIX + email;

        Boolean exists = redisTemplate.hasKey(key);

        if(Boolean.TRUE.equals(exists)){
            throw new RuntimeException("Please wait 60 seconds before try again");
        }

        redisTemplate.opsForValue().set(key,"1",OTP_COOLDOWN);
    }

    private void checkOtpVerificationLimit(String email){
        String Key = OTP_VERIFY_LIMIT_PREFIX + email;

        Long count = redisTemplate.opsForValue().increment(Key);

        if(count != null && count == 1){
            redisTemplate.expire(Key, OTP_VERIFY_WINDOW);
        }

        if(count != null && count >  MAX_OTP_VERIFY_ATTEMPTS){
            throw new RuntimeException("Too Many requests please try again");
        }
    }


    public ResponseEntity<?> registerUser(RegisterUser registerUser) {
        if(userJpaRepository.existsByEmail(registerUser.getEmail())) {
            throw new UserNotFoundException("User with email " + registerUser.getEmail() + " already exists");
        }

        User user = new User();
        user.setUsername(registerUser.getUsername());
        user.setEmail(registerUser.getEmail());
        user.setPassword(passwordEncoder.encode(registerUser.getPassword()));
        user.setEnabled(false);

        userJpaRepository.save(user);

        checkOtpSendLimit(registerUser.getEmail());


        checkOtpCooldown(registerUser.getEmail());

        String otp = generateOTP();

        String otpKey = EMAIL_OTP_PREFIX + registerUser.getEmail();

        redisTemplate.opsForValue().set(otpKey, otp,OTP_EXPIRATION);

        emailService.sendEmail(
                user.getEmail(),
                "EMAIL VERIFICATION",
                """
                        Hello %s,
    
                Your OTP is: %s
    
                This OTP is valid for 5 minutes.
                        """.formatted(user.getUsername(), otp)
        );

        return ResponseEntity.ok(new APIResponse(true,user.getUsername() + " Successfully registered Please Check Your Email For OTP."));
    }

    public ResponseEntity<?> verifyOTP(VerifyOTP verifyOTP){
        if(!userJpaRepository.existsByEmail(verifyOTP.getEmail())) {
            throw new InvalidEmailException("Email " + verifyOTP.getEmail() + " does not exist");
        }

        checkOtpVerificationLimit(verifyOTP.getEmail());

        String key =  EMAIL_OTP_PREFIX+verifyOTP.getEmail();

        Object storedKey = redisTemplate.opsForValue().get(key);

        if(storedKey == null) {
            throw new InvalidOTPException("Invalid OTP");
        }

        if(!storedKey.equals(verifyOTP.getOtp())) {
            throw new InvalidOTPException("Invalid OTP");
        }

        User user = userJpaRepository.findByEmail(verifyOTP.getEmail());

        user.setEnabled(true);

        userJpaRepository.save(user);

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

        return ResponseEntity.ok(new APIResponse(true, "Account Verified Successfully"));
    }

    public Long getFailedLoginAttempts(String email){
        String key = LOGIN_ATTEMPTS + email;

        long now = System.currentTimeMillis();
        long windowStart = now - WINDOW.toMillis();

        redisTemplate.opsForZSet().removeRangeByScore(key,0,windowStart);

        return redisTemplate.opsForZSet().zCard(key);

    }

    public ResponseEntity<?> login(LoginRequest loginRequest){

        String email = loginRequest.getEmail();
        checkLoginAttempts(email);
//        recordFailedAndLogined(email);

        User user1 = userJpaRepository.findByEmail(loginRequest.getEmail());

        if(user1 == null) {
            throw new UserNotFoundException("User with email " + loginRequest.getEmail() + " does not exist");
        }

        System.out.println("USER FOUND");

        if(!user1.isEnabled()) {
            throw new InvalidOTPException("Please Verify your Email");
        }

        System.out.println("USER ENABLED");
            System.out.println("BEFORE AUTHENTICATION");

            try {
                Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(loginRequest.getEmail(), loginRequest.getPassword()));

                System.out.println("AUTHENTICATION SUCCESS");
                String token = null;
                String refreshToken = null;

                if (authentication.isAuthenticated()) {
                    token = jwtService.generateToken(loginRequest.getEmail());
                    refreshToken = jwtService.generateRefreshToken(loginRequest.getEmail());

                    redisService.saveRefreshToken(user1.getUsername(), refreshToken);


                    return ResponseEntity.ok(new APIResponse(true, token));
                }
            }catch(AuthenticationException e){

                recordFailedLogined(email);

                Long attempts = getFailedLoginAttempts(email);

                System.out.println("Failed attempts : "+attempts);

                if(attempts >= MAX_LOGIN_ATTEMPTS){

                    System.out.println("Too Many requests please try again");
                    System.out.println("User email: " + user1.getEmail());

                    emailService.sendEmail(
                            email,
                            "Security Alert - Multiple Failed Login Attempts",
                            """
                            Hello %s,
        
                            We detected %d failed login attempts on your account
                            within the last 10 minutes.
        
                            If this was not you, please change your password
                            immediately.
        
                            Regards,
                            Security Team
                            """.formatted(
                                    user1.getUsername(),
                                    attempts
                            )
                    );
                }
                throw new RuntimeException("Too many failed login attempts. Please try again later");
            }
            return ResponseEntity.ok(new APIResponse(true, "Login Successfully"));
    }

    public ResponseEntity<?> logout(HttpServletRequest request, Authentication authentication){
        String authHeader = request.getHeader("Authorization");

        if(authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new InvalidOTPException("Invalid OTP");
        }

        String token = authHeader.substring(7);

        blackList.blacklist(token);

        String email = jwtService.extractEmail(token);

        redisService.deleteRefreshToken(email);

        return ResponseEntity.ok(new APIResponse(true,"Logout Successfully"));
    }
}