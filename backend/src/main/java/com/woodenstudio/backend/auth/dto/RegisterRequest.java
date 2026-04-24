package com.woodenstudio.backend.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
    @Email(message = "Email format is invalid.")
    @NotBlank(message = "Email is required.")
    String email,

    @Email(message = "Confirm email format is invalid.")
    @NotBlank(message = "Confirm email is required.")
    String confirmEmail,

    @Size(min = 8, message = "Password must be at least 8 characters.")
    String password,

    @Pattern(regexp = "^$|^[0-9+\\-() ]{6,20}$", message = "Phone number format is invalid.")
    String phoneNumber) {
}