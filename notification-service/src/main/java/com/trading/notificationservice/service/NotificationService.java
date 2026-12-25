package com.trading.notificationservice.service;

import com.trading.notificationservice.dto.NotificationResponse;
import com.trading.notificationservice.entity.Notification;
import com.trading.notificationservice.repository.NotificationRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final JavaMailSender mailSender;


    @KafkaListener(
            topics = "order.created",
            groupId = "notification-service-group"
    )
    public void consumeOrderPlaced(
            @Payload Map<String, Object> payload
    ) {
        try {

            String userId = (String) payload.get("userId");
            String orderId = (String) payload.get("orderId");
            String symbol = (String) payload.get("symbol");
            Object rawType = payload.get("type") != null ? payload.get("type") : payload.get("orderType");
            String orderType = rawType != null ? rawType.toString() : "ORDER";
            String email = (String) payload.get("email");

            if (userId == null || orderId == null) {
                log.warn("Invalid order placed event: {}", payload);
                return;
            }

            String title = "Order Placed Successfully";

            String message = String.format(
                    "Your %s order for %s has been placed successfully. Order ID: %s",
                    orderType,
                    symbol,
                    orderId
            );

            sendNotification(userId, title, message, email);

        } catch (Exception e) {
            log.error("Failed to process order placed event", e);
            throw e;
        }
    }
    @KafkaListener(
            topics = "order.executed",
            groupId = "notification-service-group"
    )
    public void consumeOrderExecuted(
            @Payload Map<String, Object> payload
    ) {
        try {

            String userId = (String) payload.get("userId");
            String orderId = (String) payload.get("orderId");
            String symbol = (String) payload.get("symbol");
            Object rawType = payload.get("type") != null ? payload.get("type") : payload.get("orderType");
            String orderType = rawType != null ? rawType.toString() : "ORDER";
            String email = (String) payload.get("email");

            if (userId == null || orderId == null) {
                log.warn("Invalid order executed event: {}", payload);
                return;
            }
            String title = "Order Executed Successfully";

            String message = String.format(
                    "Your %s order for %s has been executed successfully. Order ID: %s",
                    orderType,
                    symbol,
                    orderId
            );
            sendNotification(userId, title, message, email);

        } catch (Exception e) {
            log.error("Failed to process order executed event", e);
            throw e;
        }
    }
    @KafkaListener(
            topics = "order.failed",
            groupId = "notification-service-group"
    )
    public void consumeOrderFailed(
            @Payload Map<String, Object> payload
    ) {
        try {

            String userId = (String) payload.get("userId");
            String orderId = (String) payload.get("orderId");
            String symbol = (String) payload.get("symbol");
            Object rawReason = payload.get("failureReason") != null ? payload.get("failureReason") : payload.get("reason");
            String reason = rawReason != null ? rawReason.toString() : null;
            String email = (String) payload.get("email");

            if (userId == null || orderId == null) {
                log.warn("Invalid order failed event: {}", payload);
                return;
            }
            String title = "Order Failed";
            String message = String.format(
                    "Your order for %s could not be completed. Order ID: %s. Reason: %s",
                    symbol,
                    orderId,
                    reason != null ? reason : "An unexpected error occurred."
            );
            sendNotification(userId, title, message, email);

        } catch (Exception e) {
            log.error("Failed to process order failed event", e);
            throw e;
        }
    }
    @KafkaListener(
            topics = "order.cancelled",
            groupId = "notification-service-group"
    )
    public void consumeOrderCancelled(
            @Payload Map<String, Object> payload
    ) {
        try {
            String userId = (String) payload.get("userId");
            String orderId = (String) payload.get("orderId");
            String symbol = (String) payload.get("symbol");
            String email = (String) payload.get("email");
            if (userId == null || orderId == null) {
                log.warn("Invalid order cancelled event: {}", payload);
                return;
            }
            String title = "Order Cancelled";
            String message = String.format(
                    "Your order for %s has been cancelled. Order ID: %s",
                    symbol,
                    orderId
            );
            sendNotification(userId, title, message, email);
        } catch (Exception e) {
            log.error("Failed to process order cancelled event", e);
            throw e;
        }
    }
    private void sendNotification(
            String userId,
            String title,
            String message,
            String email
    ) {
        Notification notification = Notification.builder()
                .userId(userId)
                .title(title)
                .message(message)
                .isRead(false)
                .build();
        Notification savedNotification =
                notificationRepository.save(notification);
        NotificationResponse response = new NotificationResponse(
                savedNotification.getId(),
                savedNotification.getUserId(),
                savedNotification.getTitle(),
                savedNotification.getMessage(),
                savedNotification.isRead(),
                savedNotification.getCreatedAt()
        );
        log.info("Notification saved for user: {}", userId);

        // 2. WebSocket delivery
        try {

            messagingTemplate.convertAndSendToUser(
                    userId,
                    "/queue/notifications",
                    response
            );
        } catch (Exception e) {

            log.error(
                    "WebSocket delivery failed for user: {}",
                    userId,
                    e
            );
        }
        if (email != null && !email.isBlank()) {
            try {
                SimpleMailMessage mail = new SimpleMailMessage();
                mail.setTo(email);
                mail.setSubject(title);
                mail.setText(message);
                mailSender.send(mail);
            } catch (Exception e) {
                log.error(
                        "Email delivery failed for user: {}",
                        userId,
                        e
                );
            }
        }
    }
    public List<NotificationResponse> getUserNotifications(String userId) {
        return notificationRepository
                .findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    public List<NotificationResponse> getUnreadNotifications(String userId) {
        return notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    public long getUnreadCount(String userId) {
        return notificationRepository
                .countByUserIdAndIsReadFalse(userId);
    }
    public void markAsRead(String userId, String notificationId) {
        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() -> new RuntimeException(
                        "Notification not found: " + notificationId
                ));
        if (!notification.getUserId().equals(userId)) {
            throw new RuntimeException("Unauthorized notification access");
        }
        notification.setRead(true);

        notificationRepository.save(notification);
    }
    public void markAllAsRead(String userId) {
        List<Notification> notifications = notificationRepository
                .findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);

        notifications.forEach(notification -> notification.setRead(true));
        notificationRepository.saveAll(notifications);
    }
    private NotificationResponse mapToResponse(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getUserId(),
                notification.getTitle(),
                notification.getMessage(),
                notification.isRead(),
                notification.getCreatedAt()
        );
    }

}