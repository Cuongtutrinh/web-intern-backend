package com.example.demo.service;

import com.example.demo.dto.request.CreateOrderRequest;
import com.example.demo.dto.request.UpdateOrderStatusRequest;
import com.example.demo.dto.response.OrderItemResponse;
import com.example.demo.dto.response.OrderResponse;
import com.example.demo.entity.*;
import com.example.demo.enums.OrderStatus;
import com.example.demo.enums.PaymentStatus;
import com.example.demo.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class OrderService {

    OrderRepository orderRepository;
    OrderItemRepository orderItemRepository;
    CartItemRepository cartItemRepository;
    UserAddressRepository addressRepository;
    UserRepository userRepository;
    SimpMessagingTemplate messagingTemplate;
    NotificationService notificationService;

    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        UserAddress address = addressRepository.findById(request.getAddressId())
                .orElseThrow(() -> new RuntimeException("Address not found"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Unauthorized");
        }

        List<CartItem> cartItems = cartItemRepository.findAllById(request.getCartItemIds());

        if (cartItems.isEmpty()) {
            throw new RuntimeException("No cart items selected");
        }

        boolean allBelongToUser = cartItems.stream()
                .allMatch(item -> item.getCart().getUser().getId().equals(user.getId()));

        if (!allBelongToUser) {
            throw new RuntimeException("Invalid cart items");
        }

        BigDecimal totalPrice = cartItems.stream()
                .map(CartItem::getSubTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Integer totalItems = cartItems.stream()
                .mapToInt(CartItem::getQuantity)
                .sum();

        String orderCode = generateOrderCode();

        Order order = Order.builder()
                .orderCode(orderCode)
                .user(user)
                .totalPrice(totalPrice)
                .totalItems(totalItems)
                .deliveryName(address.getFullName())
                .deliveryPhone(address.getPhoneNumber())
                .deliveryAddress(address.getAddress())
                .deliveryCity(address.getCity())
                .deliveryDistrict(address.getDistrict())
                .deliveryWard(address.getWard())
                .paymentStatus(PaymentStatus.PENDING)
                .paymentMethod("BANK_TRANSFER")
                .status(OrderStatus.PENDING)
                .note(request.getNote())
                .build();

        order = orderRepository.save(order);

        for (CartItem cartItem : cartItems) {
            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(cartItem.getProduct())
                    .quantity(cartItem.getQuantity())
                    .price(cartItem.getProduct().getPrice())
                    .productName(cartItem.getProduct().getName())
                    .productImageUrl(cartItem.getProduct().getImageUrl())
                    .build();

            orderItemRepository.save(orderItem);
            order.getItems().add(orderItem);
        }

        cartItemRepository.deleteAll(cartItems);

        log.info("Order created: {} for user: {}", orderCode, username);

        // Send notification to user
        notificationService.createNotification(
                username,
                "Đơn hàng đã được tạo",
                "Đơn hàng " + orderCode + " đã được tạo thành công. Vui lòng thanh toán để hoàn tất đơn hàng.",
                "SUCCESS",
                "my-orders.html"
        );

        messagingTemplate.convertAndSend("/topic/admin/orders", mapToResponse(order));

        return mapToResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getUserOrders() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return orderRepository.findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderByCode(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!order.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Unauthorized");
        }

        return mapToResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAllOrders()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Khách chỉ được hủy đơn của chính mình khi đơn còn chờ xác nhận
    @Transactional
    public OrderResponse cancelMyOrder(String orderCode, String cancelReason) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        if (!order.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Unauthorized");
        }
        if (order.getStatus() != OrderStatus.PENDING) {
            throw new RuntimeException("Only pending orders can be cancelled");
        }

        UpdateOrderStatusRequest request = new UpdateOrderStatusRequest();
        request.setStatus(OrderStatus.CANCELLED);
        request.setCancelReason(cancelReason);
        return updateOrderStatus(orderCode, request);
    }

    @Transactional
    public OrderResponse updateOrderStatus(String orderCode, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        OrderStatus oldStatus = order.getStatus();
        OrderStatus newStatus = request.getStatus();

        order.setStatus(newStatus);

        switch (newStatus) {
            case CONFIRMED:
                order.setConfirmedAt(LocalDateTime.now());
                break;
            case PREPARING:
                order.setPreparingAt(LocalDateTime.now());
                break;
            case SHIPPING:
                order.setShippingAt(LocalDateTime.now());
                break;
            case DELIVERED:
                order.setDeliveredAt(LocalDateTime.now());
                break;
            case CANCELLED:
                order.setCancelledAt(LocalDateTime.now());
                order.setCancelReason(request.getCancelReason());
                break;
        }

        order = orderRepository.save(order);

        // Send notification
        String message = getNotificationMessage(newStatus, orderCode);
        String notificationType = getNotificationType(newStatus);

        notificationService.createNotification(
                order.getUser().getUsername(),
                "Cập nhật đơn hàng",
                message,
                notificationType,
                "my-orders.html"
        );

        log.info("Order {} status changed from {} to {}", orderCode, oldStatus, newStatus);

        messagingTemplate.convertAndSend(
                "/topic/user/" + order.getUser().getUsername() + "/orders",
                mapToResponse(order)
        );

        return mapToResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> searchUserOrders(String keyword) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (keyword == null || keyword.trim().isEmpty()) {
            return getUserOrders();
        }

        return orderRepository.searchUserOrders(user, keyword.trim())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> searchAllOrders(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllOrders();
        }

        return orderRepository.searchAllOrders(keyword.trim())
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public void markOrderAsPaid(String orderCode, String transactionId) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            log.warn("Order {} already paid, skipping", orderCode);
            return;
        }

        order.setPaymentStatus(PaymentStatus.PAID);
        order.setBankTransactionId(transactionId);
        order.setPaidAt(LocalDateTime.now());

        boolean autoConfirmed = false;
        if (order.getStatus() == OrderStatus.PENDING) {
            order.setStatus(OrderStatus.CONFIRMED);
            order.setConfirmedAt(LocalDateTime.now());
            autoConfirmed = true;
            log.info("Order {} auto-confirmed after payment", orderCode);
        }

        order = orderRepository.save(order);

        // Send notification
        String message = autoConfirmed
                ? "Đơn hàng " + orderCode + " đã được thanh toán và xác nhận thành công"
                : "Đơn hàng " + orderCode + " đã được thanh toán thành công";

        notificationService.createNotification(
                order.getUser().getUsername(),
                "Thanh toán thành công",
                message,
                "SUCCESS",
                "my-orders.html"
        );

        log.info("Order {} marked as PAID, transaction: {}", orderCode, transactionId);

        OrderResponse orderResponse = mapToResponse(order);

        messagingTemplate.convertAndSend(
                "/topic/user/" + order.getUser().getUsername() + "/orders",
                orderResponse
        );

        log.info("Sent WebSocket to /topic/user/{}/orders", order.getUser().getUsername());

        messagingTemplate.convertAndSend("/topic/admin/orders", orderResponse);

        log.info("Sent WebSocket to /topic/admin/orders");
    }

    // ========== PRIVATE HELPER METHODS ==========

    private String generateOrderCode() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        return "ORD" + timestamp;
    }

    private String getNotificationMessage(OrderStatus status, String orderCode) {
        switch (status) {
            case CONFIRMED:
                return "Đơn hàng " + orderCode + " đã được xác nhận và đang được xử lý";
            case PREPARING:
                return "Đơn hàng " + orderCode + " đang được chuẩn bị";
            case SHIPPING:
                return "Đơn hàng " + orderCode + " đang được vận chuyển. Vui lòng chú ý điện thoại!";
            case DELIVERED:
                return "Đơn hàng " + orderCode + " đã được giao thành công. Cảm ơn bạn đã mua hàng!";
            case CANCELLED:
                return "Đơn hàng " + orderCode + " đã bị hủy";
            default:
                return "Đơn hàng " + orderCode + " đã được cập nhật";
        }
    }

    private String getNotificationType(OrderStatus status) {
        switch (status) {
            case CONFIRMED:
            case PREPARING:
            case SHIPPING:
                return "INFO";
            case DELIVERED:
                return "SUCCESS";
            case CANCELLED:
                return "WARNING";
            default:
                return "INFO";
        }
    }

    private OrderResponse mapToResponse(Order order) {
        return OrderResponse.builder()
                .id(order.getId())
                .orderCode(order.getOrderCode())
                .username(order.getUser().getUsername())
                .items(order.getItems().stream()
                        .map(item -> OrderItemResponse.builder()
                                .id(item.getId())
                                .productId(item.getProduct().getId())
                                .productName(item.getProductName())
                                .productImageUrl(item.getProductImageUrl())
                                .price(item.getPrice())
                                .quantity(item.getQuantity())
                                .subTotal(item.getSubTotal())
                                .build())
                        .collect(Collectors.toList()))
                .totalPrice(BigDecimal.valueOf(order.getTotalPrice().longValue() + 15000))
                .totalItems(order.getTotalItems())
                .deliveryName(order.getDeliveryName())
                .deliveryPhone(order.getDeliveryPhone())
                .deliveryAddress(order.getDeliveryAddress())
                .deliveryFullAddress(String.format("%s, %s, %s, %s",
                        order.getDeliveryAddress(),
                        order.getDeliveryWard(),
                        order.getDeliveryDistrict(),
                        order.getDeliveryCity()))
                .paymentStatus(order.getPaymentStatus())
                .paymentMethod(order.getPaymentMethod())
                .bankTransactionId(order.getBankTransactionId())
                .paidAt(order.getPaidAt())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .confirmedAt(order.getConfirmedAt())
                .preparingAt(order.getPreparingAt())
                .shippingAt(order.getShippingAt())
                .deliveredAt(order.getDeliveredAt())
                .cancelledAt(order.getCancelledAt())
                .cancelReason(order.getCancelReason())
                .note(order.getNote())
                .build();
    }
}