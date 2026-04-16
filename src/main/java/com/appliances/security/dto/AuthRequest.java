package com.appliances.security.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class AuthRequest {
    @NotBlank(message = "Email is mandatory")
    @Email(message = "Must be valid email")
    private String username;
    @NotBlank(message = "Password is mandatory")
    private String password;
}
