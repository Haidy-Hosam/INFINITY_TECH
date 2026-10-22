package com.INFINITY_TECH.INFINITY_TECH.DTOs.Request;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.Locale;

@JsonIgnoreProperties(ignoreUnknown = false)
public record SignupRequestDTO(
    @NotBlank(message = "Username is required")
    @Size(min = 5, max = 50, message = "Username must be between 5 and 50 characters")
    String username,

    @Email(message = "Email must be valid")
    @NotBlank(message = "Email is required")
    String email,

    @NotBlank(message = "Password is required")
    @Size(min = 4, max = 72, message = "Password must be between 4 and 72 characters")
    String password
){
    public SignupRequestDTO {
        if (email != null) {
            email = email.trim().toLowerCase(Locale.ROOT);
        }
    }
}
