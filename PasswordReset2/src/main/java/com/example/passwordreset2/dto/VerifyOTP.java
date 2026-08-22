package com.example.passwordreset2.dto;

import lombok.Data;

@Data
public class VerifyOTP {

    private String email;

    private String otp;
}
