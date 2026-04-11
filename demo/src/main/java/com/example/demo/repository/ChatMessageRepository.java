package com.example.demo.repository;

import com.example.demo.entity.ChatMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    // Lấy tất cả tin nhắn của 1 user
    @Query("SELECT m FROM ChatMessage m WHERE " +
            "(m.senderUsername = :username OR m.receiverUsername = :username) " +
            "ORDER BY m.timestamp ASC")
    List<ChatMessage> findMessagesByUsername(@Param("username") String username);

    // Lấy tin nhắn giữa 2 user
    @Query("SELECT m FROM ChatMessage m WHERE " +
            "((m.senderUsername = :user1 AND m.receiverUsername = :user2) OR " +
            "(m.senderUsername = :user2 AND m.receiverUsername = :user1)) " +
            "ORDER BY m.timestamp ASC")
    List<ChatMessage> findConversation(@Param("user1") String user1, @Param("user2") String user2);

    // Đếm tin nhắn chưa đọc của user
    @Query("SELECT COUNT(m) FROM ChatMessage m WHERE " +
            "m.receiverUsername = :username AND m.status != 'READ'")
    long countUnreadMessages(@Param("username") String username);

    // Lấy danh sách user đã chat với admin
    @Query("SELECT DISTINCT CASE " +
            "WHEN m.senderRole = 'USER' THEN m.senderUsername " +
            "ELSE m.receiverUsername END " +
            "FROM ChatMessage m " +
            "WHERE m.senderRole = 'USER' OR m.receiverRole = 'USER'")
    List<String> findAllUserConversations();
}