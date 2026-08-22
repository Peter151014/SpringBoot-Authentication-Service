package com.example.passwordreset.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class VerifyOTP {

    @NotBlank
    private String email;
    @NotBlank
    private String otp;
}
