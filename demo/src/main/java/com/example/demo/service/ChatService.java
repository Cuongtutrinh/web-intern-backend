package com.example.demo.service;

import com.example.demo.dto.response.ChatMessageResponse;
import com.example.demo.dto.response.ConversationResponse;
import com.example.demo.entity.ChatMessage;
import com.example.demo.entity.User;
import com.example.demo.repository.ChatMessageRepository;
import com.example.demo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {
    private final ChatMessageRepository chatMessageRepository;
    private final UserRepository userRepository;

    @Transactional
    public ChatMessageResponse sendMessage(ChatMessage message) {
        ChatMessage saved = chatMessageRepository.save(message);
        log.info("Message saved: {} from {} to {}", saved.getId(), saved.getSenderUsername(), saved.getReceiverUsername());
        return convertToResponse(saved);
    }

    public List<ChatMessageResponse> getUserMessages(String username) {
        List<ChatMessage> messages = chatMessageRepository.findMessagesByUsername(username);
        return messages.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public long getUnreadCount(String username) {
        return chatMessageRepository.countUnreadMessages(username);
    }

    public List<ConversationResponse> getAdminConversations() {
        List<String> usernames = chatMessageRepository.findAllUserConversations();

        return usernames.stream()
                .map(username -> {
                    User user = userRepository.findByUsername(username).orElse(null);
                    if (user == null) {
                        log.warn("User not found: {}", username);
                        return null;
                    }

                    List<ChatMessage> userMessages = chatMessageRepository.findMessagesByUsername(username);

                    ChatMessage lastMessage = userMessages.isEmpty() ? null :
                            userMessages.get(userMessages.size() - 1);

                    long unreadCount = userMessages.stream()
                            .filter(m -> m.getSenderUsername().equals(username) &&
                                    m.getSenderRole() == ChatMessage.Role.USER &&
                                    m.getReceiverRole() == ChatMessage.Role.ADMIN &&
                                    m.getStatus() != ChatMessage.MessageStatus.READ)
                            .count();

                    return ConversationResponse.builder()
                            .username(username)
                            .email(user.getEmail())
                            .lastMessage(lastMessage != null ? lastMessage.getContent() : "")
                            .lastMessageTime(lastMessage != null ? lastMessage.getTimestamp() : null)
                            .unreadCount((int) unreadCount)
                            .build();
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(ConversationResponse::getLastMessageTime,
                        Comparator.nullsLast(Comparator.reverseOrder())))
                .collect(Collectors.toList());
    }

    @Transactional
    public void markAsReadByAdmin(String userUsername) {
        List<ChatMessage> messages = chatMessageRepository.findMessagesByUsername(userUsername);

        // Tìm tất cả tin nhắn từ USER gửi cho ADMIN chưa đọc
        List<ChatMessage> unreadMessages = messages.stream()
                .filter(m -> m.getSenderUsername().equals(userUsername) &&
                        m.getSenderRole() == ChatMessage.Role.USER &&
                        m.getReceiverRole() == ChatMessage.Role.ADMIN &&
                        m.getStatus() != ChatMessage.MessageStatus.READ)
                .collect(Collectors.toList());

        // Đánh dấu là đã đọc
        unreadMessages.forEach(m -> m.setStatus(ChatMessage.MessageStatus.READ));
        chatMessageRepository.saveAll(unreadMessages);

        log.info("Admin marked {} messages from {} as READ", unreadMessages.size(), userUsername);
    }

    @Transactional
    public void markAsReadByUser(String username) {
        List<ChatMessage> messages = chatMessageRepository.findMessagesByUsername(username);

        // Tìm tất cả tin nhắn từ ADMIN gửi cho USER chưa đọc
        List<ChatMessage> unreadMessages = messages.stream()
                .filter(m -> m.getReceiverUsername() != null &&
                        m.getReceiverUsername().equals(username) &&
                        m.getSenderRole() == ChatMessage.Role.ADMIN &&
                        m.getReceiverRole() == ChatMessage.Role.USER &&
                        m.getStatus() != ChatMessage.MessageStatus.READ)
                .collect(Collectors.toList());

        // Đánh dấu là đã đọc
        unreadMessages.forEach(m -> m.setStatus(ChatMessage.MessageStatus.READ));
        chatMessageRepository.saveAll(unreadMessages);

        log.info("User {} marked {} messages from ADMIN as READ", username, unreadMessages.size());
    }

    private ChatMessageResponse convertToResponse(ChatMessage message) {
        return ChatMessageResponse.builder()
                .id(message.getId())
                .content(message.getContent())
                .senderUsername(message.getSenderUsername())
                .senderRole(message.getSenderRole())
                .receiverUsername(message.getReceiverUsername())
                .receiverRole(message.getReceiverRole())
                .status(message.getStatus())
                .timestamp(message.getTimestamp())
                .build();
    }
}