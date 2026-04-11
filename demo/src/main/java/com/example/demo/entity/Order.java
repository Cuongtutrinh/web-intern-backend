package com.example.demo.entity;

import com.example.demo.enums.OrderStatus;
import com.example.demo.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;

    @Column(unique = true, nullable = false)
    String orderCode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    User user;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    List<OrderItem> items = new ArrayList<>();

    @Column(nullable = false, precision = 10, scale = 2)
    BigDecimal totalPrice;

    @Column(nullable = false)
    Integer totalItems;

    // Thông tin giao hàng
    @Column(nullable = false)
    String deliveryName;

    @Column(nullable = false)
    String deliveryPhone;

    @Column(nullable = false, length = 500)
    String deliveryAddress;

    @Column(nullable = false)
    String deliveryCity;

    @Column(nullable = false)
    String deliveryDistrict;

    @Column(nullable = false)
    String deliveryWard;

    // Thông tin thanh toán
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    PaymentStatus paymentStatus = PaymentStatus.PENDING;

    @Column(name = "payment_method")
    @Builder.Default
    String paymentMethod = "BANK_TRANSFER";

    @Column(name = "bank_transaction_id")
    String bankTransactionId;

    @Column(name = "paid_at")
    LocalDateTime paidAt;

    // Trạng thái đơn hàng
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    OrderStatus status = OrderStatus.PENDING;

    @Column(name = "created_at")
    LocalDateTime createdAt;

    @Column(name = "updated_at")
    LocalDateTime updatedAt;

    @Column(name = "confirmed_at")
    LocalDateTime confirmedAt;

    @Column(name = "preparing_at")
    LocalDateTime preparingAt;

    @Column(name = "shipping_at")
    LocalDateTime shippingAt;

    @Column(name = "delivered_at")
    LocalDateTime deliveredAt;

    @Column(name = "cancelled_at")
    LocalDateTime cancelledAt;

    @Column(length = 500)
    String cancelReason;

    @Column(length = 1000)
    String note;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}