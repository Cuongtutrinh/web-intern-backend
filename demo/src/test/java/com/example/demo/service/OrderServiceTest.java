package com.example.demo.service;

import com.example.demo.dto.request.CreateOrderRequest;
import com.example.demo.dto.response.OrderResponse;
import com.example.demo.entity.*;
import com.example.demo.enums.OrderStatus;
import com.example.demo.enums.PaymentStatus;
import com.example.demo.repository.*;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock OrderRepository orderRepository;
    @Mock OrderItemRepository orderItemRepository;
    @Mock CartItemRepository cartItemRepository;
    @Mock UserAddressRepository addressRepository;
    @Mock UserRepository userRepository;
    @Mock SimpMessagingTemplate messagingTemplate;
    @Mock NotificationService notificationService;

    @InjectMocks OrderService orderService;

    private final User lan = User.builder().id("u1").username("lan").build();
    private final User minh = User.builder().id("u2").username("minh").build();

    @BeforeEach
    void loginAsLan() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("lan", null, List.of()));
    }

    @AfterEach
    void logout() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createOrderTotalsSelectedItemsAndEmptiesThemFromCart() {
        List<CartItem> items = List.of(cartItem(lan, "150000", 2), cartItem(lan, "99000", 1));
        givenCheckout(lan, items);
        when(orderRepository.save(any(Order.class))).thenAnswer(call -> call.getArgument(0));

        OrderResponse order = orderService.createOrder(orderRequest());

        // 2 x 150000 + 99000 + 15000 phí giao hàng
        assertThat(order.getTotalPrice()).isEqualByComparingTo("414000");
        assertThat(order.getTotalItems()).isEqualTo(3);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
        verify(orderItemRepository, times(2)).save(any(OrderItem.class));
        verify(cartItemRepository).deleteAll(items);
    }

    @Test
    void createOrderRejectsAnotherUsersAddress() {
        when(userRepository.findByUsername("lan")).thenReturn(Optional.of(lan));
        when(addressRepository.findById(7L)).thenReturn(Optional.of(address(minh)));

        assertThatThrownBy(() -> orderService.createOrder(orderRequest()))
                .hasMessage("Unauthorized");
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrderRejectsAnotherUsersCartItems() {
        givenCheckout(lan, List.of(cartItem(minh, "150000", 1)));

        assertThatThrownBy(() -> orderService.createOrder(orderRequest()))
                .hasMessage("Invalid cart items");
        verify(orderRepository, never()).save(any());
    }

    @Test
    void customerCanCancelOwnPendingOrder() {
        givenOrder(lan, OrderStatus.PENDING);
        when(orderRepository.save(any(Order.class))).thenAnswer(call -> call.getArgument(0));

        OrderResponse order = orderService.cancelMyOrder("ORD1", "Đổi ý");

        assertThat(order.getStatus()).isEqualTo(OrderStatus.CANCELLED);
    }

    @Test
    void customerCannotCancelAnotherUsersOrder() {
        givenOrder(minh, OrderStatus.PENDING);

        assertThatThrownBy(() -> orderService.cancelMyOrder("ORD1", null)).hasMessage("Unauthorized");
        verify(orderRepository, never()).save(any());
    }

    @Test
    void customerCannotCancelOrderInDelivery() {
        givenOrder(lan, OrderStatus.SHIPPING);

        assertThatThrownBy(() -> orderService.cancelMyOrder("ORD1", null))
                .hasMessage("Only pending orders can be cancelled");
        verify(orderRepository, never()).save(any());
    }

    @Test
    void repeatedPaymentNotificationIsIgnored() {
        Order order = givenOrder(lan, OrderStatus.CONFIRMED);
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setBankTransactionId("first");

        orderService.markOrderAsPaid("ORD1", "second");

        assertThat(order.getBankTransactionId()).isEqualTo("first");
        verify(orderRepository, never()).save(any());
    }

    private void givenCheckout(User user, List<CartItem> items) {
        when(userRepository.findByUsername("lan")).thenReturn(Optional.of(user));
        when(addressRepository.findById(7L)).thenReturn(Optional.of(address(user)));
        when(cartItemRepository.findAllById(List.of(1L, 2L))).thenReturn(items);
    }

    private Order givenOrder(User owner, OrderStatus status) {
        Order order = Order.builder()
                .orderCode("ORD1").user(owner).status(status)
                .totalPrice(BigDecimal.TEN).totalItems(1)
                .build();
        when(orderRepository.findByOrderCode("ORD1")).thenReturn(Optional.of(order));
        return order;
    }

    private static CreateOrderRequest orderRequest() {
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCartItemIds(List.of(1L, 2L));
        request.setAddressId(7L);
        return request;
    }

    private static UserAddress address(User owner) {
        return UserAddress.builder().id(7L).user(owner).fullName("Lan").phoneNumber("0900000000")
                .address("1 Đường A").city("Hà Nội").district("Cầu Giấy").ward("Dịch Vọng").build();
    }

    private static CartItem cartItem(User owner, String price, int quantity) {
        Product product = Product.builder().id(1L).name("Giày").price(new BigDecimal(price)).build();
        return CartItem.builder().cart(Cart.builder().user(owner).build())
                .product(product).quantity(quantity).build();
    }
}
