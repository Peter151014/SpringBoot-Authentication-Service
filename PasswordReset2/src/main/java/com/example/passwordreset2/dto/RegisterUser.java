package com.example.passwordreset2.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterUser {

    @NotBlank(message = "Username required")
    private String username;

    @NotBlank(message = "Email required")
    private String email;

    @NotBlank
    @Size(min = 8, message = "password should be atleast 6 characters")
    private String password;
}
