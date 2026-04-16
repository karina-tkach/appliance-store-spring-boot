package com.appliances.security.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@AllArgsConstructor
@Getter
@Setter
public class RegisterRequest {
    @NotBlank(message = "Name is mandatory")
    @Size(min = 2, max = 30, message
            = "Name must be between 2 and 30 characters")
    @Pattern(regexp = "^[A-ZА-ЯЄЇҐІ][a-zа-яєґії]+(?: [A-ZА-ЯҐЄЇІ][a-zа-яєґїі]*)?$", message = "Name must have valid characters")
    private String name;
    @NotBlank(message = "Email is mandatory")
    @Email(message = "Must be valid email")
    private String email;
    @NotBlank(message = "Password is mandatory")
    @Size(min = 8, max = 20, message
            = "Password must be between 8 and 20 characters")
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).+$", message = "Password must have at least 1 uppercase, 1 lowercase letter and 1 digit")
    private String password;
}
