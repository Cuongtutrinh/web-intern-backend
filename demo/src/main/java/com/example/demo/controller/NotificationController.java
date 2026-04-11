package com.example.demo.controller;

import com.example.demo.dto.request.ApiResponse;
import com.example.demo.entity.Notification;
import com.example.demo.service.NotificationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class NotificationController {

    final NotificationService notificationService;

    @GetMapping
    public ApiResponse<List<Notification>> getNotifications(Authentication authentication) {
        String username = authentication.getName();
        ApiResponse<List<Notification>> response = new ApiResponse<>();
        response.setResult(notificationService.getUserNotifications(username));
        return response;
    }

    @GetMapping("/unread-count")
    public ApiResponse<Long> getUnreadCount(Authentication authentication) {
        String username = authentication.getName();
        ApiResponse<Long> response = new ApiResponse<>();
        response.setResult(notificationService.getUnreadCount(username));
        return response;
    }

    @PutMapping("/{id}/read")
    public ApiResponse<Void> markAsRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        ApiResponse<Void> response = new ApiResponse<>();
        response.setMessage("Đánh dấu đã đọc thành công");
        return response;
    }

    @PutMapping("/read-all")
    public ApiResponse<Void> markAllAsRead(Authentication authentication) {
        String username = authentication.getName();
        notificationService.markAllAsRead(username);
        ApiResponse<Void> response = new ApiResponse<>();
        response.setMessage("Đánh dấu tất cả đã đọc thành công");
        return response;
    }
}