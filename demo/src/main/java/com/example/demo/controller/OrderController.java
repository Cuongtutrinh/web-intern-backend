package com.example.demo.controller;

import com.example.demo.dto.request.CreateOrderRequest;
import com.example.demo.dto.request.UpdateOrderStatusRequest;
import com.example.demo.dto.request.ApiResponse;
import com.example.demo.dto.response.OrderResponse;
import com.example.demo.dto.response.VietQRResponse;
import com.example.demo.service.OrderService;
import com.example.demo.service.VietQRService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;
    private final VietQRService vietQRService;

    @PostMapping
    public ResponseEntity<ApiResponse<OrderResponse>> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {
        log.info("POST /api/orders - Request: {}", request);
        OrderResponse response = orderService.createOrder(request);
        return ResponseEntity.ok(ApiResponse.<OrderResponse>builder()
                .code(0)
                .message("Order created successfully")
                .result(response)
                .build());
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getUserOrders() {
        List<OrderResponse> orders = orderService.getUserOrders();
        return ResponseEntity.ok(ApiResponse.<List<OrderResponse>>builder()
                .code(0)
                .message("Success")
                .result(orders)
                .build());
    }

    @GetMapping("/{orderCode}")
    public ResponseEntity<ApiResponse<OrderResponse>> getOrder(@PathVariable String orderCode) {
        OrderResponse order = orderService.getOrderByCode(orderCode);
        return ResponseEntity.ok(ApiResponse.<OrderResponse>builder()
                .code(0)
                .message("Success")
                .result(order)
                .build());
    }

    @GetMapping("/{orderCode}/qr")
    public ResponseEntity<ApiResponse<VietQRResponse>> getQRCode(@PathVariable String orderCode) {
        VietQRResponse qr = vietQRService.generateQRCode(orderCode);
        return ResponseEntity.ok(ApiResponse.<VietQRResponse>builder()
                .code(0)
                .message("QR code generated")
                .result(qr)
                .build());
    }

    @PutMapping("/{orderCode}/cancel")
    public ResponseEntity<ApiResponse<OrderResponse>> cancelMyOrder(
            @PathVariable String orderCode,
            @RequestParam(required = false) String reason) {
        return ResponseEntity.ok(ApiResponse.<OrderResponse>builder()
                .code(0)
                .message("Order cancelled")
                .result(orderService.cancelMyOrder(orderCode, reason))
                .build());
    }

    // ADMIN endpoints
    @GetMapping("/admin/all")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> getAllOrders() {
        List<OrderResponse> orders = orderService.getAllOrders();
        return ResponseEntity.ok(ApiResponse.<List<OrderResponse>>builder()
                .code(0)
                .message("Success")
                .result(orders)
                .build());
    }

    @PutMapping("/admin/{orderCode}/status")
    public ResponseEntity<ApiResponse<OrderResponse>> updateOrderStatus(
            @PathVariable String orderCode,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        log.info("PUT /api/orders/admin/{}/status - Request: {}", orderCode, request);
        OrderResponse response = orderService.updateOrderStatus(orderCode, request);
        return ResponseEntity.ok(ApiResponse.<OrderResponse>builder()
                .code(0)
                .message("Order status updated")
                .result(response)
                .build());
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> searchUserOrders(
            @RequestParam(required = false) String keyword) {
        List<OrderResponse> orders = orderService.searchUserOrders(keyword);
        return ResponseEntity.ok(ApiResponse.<List<OrderResponse>>builder()
                .code(0)
                .message("Success")
                .result(orders)
                .build());
    }

    @GetMapping("/admin/search")
    public ResponseEntity<ApiResponse<List<OrderResponse>>> searchAllOrders(
            @RequestParam(required = false) String keyword) {
        List<OrderResponse> orders = orderService.searchAllOrders(keyword);
        return ResponseEntity.ok(ApiResponse.<List<OrderResponse>>builder()
                .code(0)
                .message("Success")
                .result(orders)
                .build());
    }
}