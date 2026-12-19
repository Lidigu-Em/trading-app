package com.trading.userservice.dto;

import java.math.BigDecimal;

public record AuthResponse(

        String userId,
        String email,
        String firstname,
        String lastname,
        BigDecimal walletBalance,
        String accessToken,
        String refreshToken,
        String tokenType

) {
    public AuthResponse {
        if (tokenType == null || tokenType.isBlank()) {
            tokenType = "Bearer";
        }
    }
}
