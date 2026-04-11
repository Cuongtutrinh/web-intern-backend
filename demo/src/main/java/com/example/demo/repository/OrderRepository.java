package com.example.demo.repository;

import com.example.demo.entity.Order;
import com.example.demo.enums.OrderStatus;
import com.example.demo.entity.User;
import com.example.demo.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    Optional<Order> findByOrderCode(String orderCode);

    List<Order> findByUserOrderByCreatedAtDesc(User user);

    @Query("SELECT o FROM Order o ORDER BY o.createdAt DESC")
    List<Order> findAllOrders();

    // Search for user's orders
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN o.items oi " +
            "WHERE o.user = :user AND (" +
            "LOWER(o.orderCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(oi.productName) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
            "ORDER BY o.createdAt DESC")
    List<Order> searchUserOrders(@Param("user") User user, @Param("keyword") String keyword);

    // Search all orders (admin)
    @Query("SELECT DISTINCT o FROM Order o LEFT JOIN o.items oi " +
            "WHERE LOWER(o.orderCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(oi.productName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(o.user.username) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(o.deliveryName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "ORDER BY o.createdAt DESC")
    List<Order> searchAllOrders(@Param("keyword") String keyword);

    /*-------DASHBOARD--------*/

    Long countByPaymentStatus(PaymentStatus paymentStatus);

    Long countByStatus(OrderStatus status);

    @Query("SELECT SUM(o.totalPrice) FROM Order o WHERE o.paymentStatus = :paymentStatus")
    BigDecimal sumTotalPriceByPaymentStatus(@Param("paymentStatus") PaymentStatus paymentStatus);

    @Query("SELECT AVG(o.totalPrice) FROM Order o " +
            "WHERE MONTH(o.createdAt) = :month " +
            "AND YEAR(o.createdAt) = :year " +
            "AND o.paymentStatus = :paymentStatus")
    BigDecimal getAverageRevenueByMonthAndYear(
            @Param("month") int month,
            @Param("year") int year,
            @Param("paymentStatus") PaymentStatus paymentStatus
    );
}