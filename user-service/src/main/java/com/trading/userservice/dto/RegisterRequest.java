package com.trading.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record RegisterRequest(
        @NotBlank(message = "email is required")
        @Email(message = "invalid email format")
        String email,
        @NotBlank(message = "password is required")
        @Size(min = 6, message = "password must be at least 6 characters long")
        String password,
        @NotBlank(message = "firstname is required")
        String firstname,
        @NotBlank(message = "lastname is required")
        String lastname,
        BigDecimal initialDeposit
) {
    public RegisterRequest {
        if (initialDeposit == null) {
            initialDeposit = BigDecimal.valueOf(10000);
        }
    }
}
