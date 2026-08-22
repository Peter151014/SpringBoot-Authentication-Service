package com.example.passwordreset.controller;

import com.example.passwordreset.dto.*;
import com.example.passwordreset.model.User;
import com.example.passwordreset.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;


//    @PostMapping("/register")
//    public ResponseEntity<?> registerUser(@RequestBody String body) {
//
//        System.out.println("RAW BODY = " + body);
//
//        return ResponseEntity.ok().build();
//    }


    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody RegisterUser registerUser){

        System.out.println("Username : "+registerUser.getUsername());
        System.out.println("Email : "+registerUser.getEmail());

        return userService.RegisterUser(registerUser);
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyOTP(@Valid @RequestBody VerifyOTP verifyOTP){
        System.out.println("OTP : "+verifyOTP.getOtp());
        System.out.println("Email : "+verifyOTP.getEmail());

        return userService.verifyOTP(verifyOTP);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest){
        return userService.login(loginRequest);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, Authentication authentication){
        return userService.logout(request, authentication);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest forgotPasswordRequest){
        return userService.forgotPassword(forgotPasswordRequest);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPassword resetPassword){
        return userService.resetPassword(resetPassword);
    }


}
