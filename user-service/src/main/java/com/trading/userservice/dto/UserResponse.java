package com.trading.userservice.dto;

import com.trading.userservice.entity.UserStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UserResponse(
        String id,
        String email,
        String firstname,
        String lastname,
        BigDecimal walletBalance,
        UserStatus status,
        LocalDateTime createdAt
) {
}
