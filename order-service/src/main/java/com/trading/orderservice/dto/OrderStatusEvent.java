package com.trading.orderservice.dto;

import com.trading.orderservice.enums.OrderStatus;
import com.trading.orderservice.enums.OrderType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record OrderStatusEvent(
        String orderId,
        String userId,
        String symbol,
        OrderType type,
        int quantity,
        BigDecimal price,
        BigDecimal totalAmount,
        OrderStatus status,
        String failureReason,
        LocalDateTime timestamp
) {}
