package com.example.demo.dto.response;

import com.example.demo.enums.OrderStatus;
import com.example.demo.enums.PaymentStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponse {
    private Long id;
    private String orderCode;
    private String username;
    private List<OrderItemResponse> items;
    private BigDecimal totalPrice;
    private Integer totalItems;

    // Delivery info
    private String deliveryName;
    private String deliveryPhone;
    private String deliveryAddress;
    private String deliveryFullAddress;

    // Payment info
    private PaymentStatus paymentStatus;
    private String paymentMethod;
    private String bankTransactionId;
    private LocalDateTime paidAt;

    // Order status
    private OrderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime confirmedAt;
    private LocalDateTime preparingAt;
    private LocalDateTime shippingAt;
    private LocalDateTime deliveredAt;
    private LocalDateTime cancelledAt;
    private String cancelReason;
    private String note;
}