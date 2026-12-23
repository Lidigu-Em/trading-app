package com.trading.notificationservice.controller;

import com.trading.notificationservice.dto.NotificationResponse;
import com.trading.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @GetMapping
    public ResponseEntity<List<NotificationResponse>> getNotifications(
            Principal principal
    ) {
        String userId = principal.getName();

        return ResponseEntity.ok(
                notificationService.getUserNotifications(userId)
        );
    }
    @GetMapping("/unread")
    public ResponseEntity<List<NotificationResponse>> getUnreadNotifications(
            Principal principal
    ) {
        String userId = principal.getName();

        return ResponseEntity.ok(
                notificationService.getUnreadNotifications(userId)
        );
    }
    @GetMapping("/unread/count")
    public ResponseEntity<Long> getUnreadCount(
            Principal principal
    ) {
        String userId = principal.getName();

        return ResponseEntity.ok(
                notificationService.getUnreadCount(userId)
        );
    }
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<Void> markAsRead(
            Principal principal,
            @PathVariable String notificationId
    ) {
        notificationService.markAsRead(
                principal.getName(),
                notificationId
        );

        return ResponseEntity.noContent().build();
    }
    @PatchMapping("/read-all")
    public ResponseEntity<Void> markAllAsRead(
            Principal principal
    ) {
        notificationService.markAllAsRead(principal.getName());

        return ResponseEntity.noContent().build();
    }
}
