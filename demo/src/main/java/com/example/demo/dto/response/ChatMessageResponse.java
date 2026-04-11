package com.example.demo.dto.response;

import com.example.demo.entity.ChatMessage;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ChatMessageResponse {
    Long id;
    String content;
    String senderUsername;
    ChatMessage.Role senderRole;
    String receiverUsername;
    ChatMessage.Role receiverRole;
    ChatMessage.MessageStatus status;
    LocalDateTime timestamp;
}