package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
@Table(name = "chat_messages")
public class ChatMessage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    String content;

    @Column(nullable = false)
    String senderUsername;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    Role senderRole;

    String receiverUsername;

    @Enumerated(EnumType.STRING)
    Role receiverRole;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    MessageStatus status = MessageStatus.SENT;

    @Column(nullable = false)
    LocalDateTime timestamp;

    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
    }

    public enum Role {
        USER, ADMIN
    }

    public enum MessageStatus {
        SENT, DELIVERED, READ
    }
}