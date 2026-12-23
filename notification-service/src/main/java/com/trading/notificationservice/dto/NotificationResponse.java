package com.trading.notificationservice.dto;

import java.time.LocalDateTime;

public record NotificationResponse(
        String id,
        String userId,
        String title,
        String message,
        boolean isRead,
        LocalDateTime createdAt
) {
}
