package com.trading.userservice.dto;


import java.math.BigDecimal;

public record UserRegisteredEvent(
        String userId,
        String email,
        String firstName,
        String lastName,
        BigDecimal walletBalance
) {}
