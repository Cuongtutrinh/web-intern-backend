package com.example.demo.repository;

import com.example.demo.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByUsernameOrderByCreatedAtDesc(String username);

    @Query("SELECT COUNT(n) FROM Notification n WHERE n.username = :username AND n.isRead = false")
    long countUnreadByUsername(String username);

    List<Notification> findTop10ByUsernameOrderByCreatedAtDesc(String username);
}