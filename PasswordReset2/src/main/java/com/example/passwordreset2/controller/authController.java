package com.example.passwordreset2.controller;

import com.example.passwordreset2.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class authController {

    @Autowired
    private UserService userService;

//    @PostMapping("/login")
//    public ResponseEntity<?> login
}
