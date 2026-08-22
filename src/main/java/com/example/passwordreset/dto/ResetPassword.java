package com.example.passwordreset.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ResetPassword {

    @NotBlank
    private String email;

    @NotBlank
    private String otp;

    @NotBlank
    @Size(min = 6,message = "at least 6 characters")
    private String newPassword;

    @NotBlank
    @Size(min = 6,message = "at least 6 characters")
    private String confirmPassword;
}
