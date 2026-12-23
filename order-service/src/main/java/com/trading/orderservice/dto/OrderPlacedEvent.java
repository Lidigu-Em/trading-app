package com.trading.orderservice.dto;

import com.trading.orderservice.enums.OrderType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderPlacedEvent(
        String orderId,
        String userId,
        String symbol,
        OrderType type,
        int quantity,
        BigDecimal price,
        BigDecimal totalAmount,
        LocalDateTime createdAt
) {
}
