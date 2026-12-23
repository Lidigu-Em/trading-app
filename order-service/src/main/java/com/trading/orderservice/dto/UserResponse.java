package com.trading.orderservice.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record UserResponse(
        String id,
        String email,
        String firstname,
        String lastname,
        BigDecimal walletBalance,
        LocalDateTime createdAt
) {}
