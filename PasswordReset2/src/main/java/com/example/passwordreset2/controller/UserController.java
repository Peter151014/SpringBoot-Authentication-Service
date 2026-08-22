package com.example.passwordreset2.controller;

import com.example.passwordreset2.dto.LoginRequest;
import com.example.passwordreset2.dto.RegisterUser;
import com.example.passwordreset2.dto.VerifyOTP;
import com.example.passwordreset2.model.User;
import com.example.passwordreset2.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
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

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterUser registerUser) {
        System.out.println(registerUser);
        return userService.registerUser(registerUser);
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(@RequestBody VerifyOTP  verifyOTP) {
        return userService.verifyOTP(verifyOTP);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest){
        return userService.login(loginRequest);
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request, Authentication authentication){
        return userService.logout(request, authentication);
    }
}
