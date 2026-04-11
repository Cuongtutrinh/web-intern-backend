package com.example.demo.controller;

import com.example.demo.dto.request.ApiResponse;
import com.example.demo.dto.response.ChatMessageResponse;
import com.example.demo.dto.response.ConversationResponse;
import com.example.demo.entity.ChatMessage;
import com.example.demo.service.ChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
@Slf4j
public class ChatController {
    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    // USER ENDPOINTS

    @GetMapping("/user/messages")
    public ApiResponse<List<ChatMessageResponse>> getUserMessages(Authentication auth) {
        String username = auth.getName();
        log.info("Loading messages for user: {}", username);

        List<ChatMessageResponse> messages = chatService.getUserMessages(username);

        return ApiResponse.<List<ChatMessageResponse>>builder()
                .code(0)
                .message("Success")
                .result(messages)
                .build();
    }

    @GetMapping("/unread-count")
    public ApiResponse<Long> getUnreadCount(Authentication auth) {
        String username = auth.getName();
        long count = chatService.getUnreadCount(username);

        return ApiResponse.<Long>builder()
                .code(0)
                .message("Success")
                .result(count)
                .build();
    }

    @PostMapping("/user/mark-read")
    public ApiResponse<Void> userMarkAsRead(Authentication auth) {
        String username = auth.getName();
        log.info("User {} marking messages as read", username);

        chatService.markAsReadByUser(username);

        return ApiResponse.<Void>builder()
                .code(0)
                .message("Messages marked as read")
                .build();
    }

    // ADMIN ENDPOINTS

    @GetMapping("/admin/conversations")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<List<ConversationResponse>> getAdminConversations(Authentication auth) {
        log.info("Admin {} loading conversations", auth.getName());

        List<ConversationResponse> conversations = chatService.getAdminConversations();

        return ApiResponse.<List<ConversationResponse>>builder()
                .code(0)
                .message("Success")
                .result(conversations)
                .build();
    }

    @GetMapping("/admin/messages/{username}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<List<ChatMessageResponse>> getConversationMessages(
            @PathVariable String username,
            Authentication auth) {
        log.info("Admin {} loading messages with user {}", auth.getName(), username);

        List<ChatMessageResponse> messages = chatService.getUserMessages(username);

        return ApiResponse.<List<ChatMessageResponse>>builder()
                .code(0)
                .message("Success")
                .result(messages)
                .build();
    }

    @PostMapping("/admin/mark-read/{username}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    public ApiResponse<Void> adminMarkAsRead(
            @PathVariable String username,
            Authentication auth) {
        String adminUsername = auth.getName();
        log.info("Admin {} marking messages from {} as read", adminUsername, username);

        chatService.markAsReadByAdmin(username);

        return ApiResponse.<Void>builder()
                .code(0)
                .message("Messages marked as read")
                .build();
    }

    // WEBSOCKET ENDPOINTS

    @MessageMapping("/chat.send")
    public void sendMessage(@Payload ChatMessage message, Principal principal) {
        log.info("=== Received WebSocket Message ===");
        log.info("Content: {}", message.getContent());
        log.info("Sender Role: {}", message.getSenderRole());
        log.info("Receiver Username: {}", message.getReceiverUsername());

        if (principal != null) {
            message.setSenderUsername(principal.getName());
            log.info("Set sender username from principal: {}", message.getSenderUsername());
        } else if (message.getSenderUsername() != null) {
            log.info("Using sender username from message: {}", message.getSenderUsername());
        } else {
            log.error("Cannot determine sender username!");
            return;
        }

        if (message.getContent() == null || message.getContent().trim().isEmpty()) {
            log.error("Message content is empty");
            return;
        }

        try {
            ChatMessageResponse response = chatService.sendMessage(message);
            log.info("Message saved to database with ID: {}", response.getId());

            messagingTemplate.convertAndSend("/topic/admin/messages", response);
            log.info("Message sent to /topic/admin/messages");

            if (message.getReceiverUsername() != null) {
                String userDestination = "/topic/user/" + message.getReceiverUsername() + "/messages";
                messagingTemplate.convertAndSend(userDestination, response);
                log.info("Message sent to user: {}", userDestination);
            }

            if (message.getSenderRole() == ChatMessage.Role.USER) {
                messagingTemplate.convertAndSend("/topic/admin/messages", response);
                log.info("User message also sent to admin");
            }

            log.info("=== Message Processing Complete ===");

        } catch (Exception e) {
            log.error("Error processing message: ", e);
        }
    }
}