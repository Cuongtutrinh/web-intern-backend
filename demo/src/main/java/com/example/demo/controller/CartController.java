package com.example.demo.controller;

import com.example.demo.dto.request.AddToCartRequest;
import com.example.demo.dto.request.ApiResponse;
import com.example.demo.dto.response.CartResponse;
import com.example.demo.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class CartController {

    CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<ApiResponse<CartResponse>> addToCart(@Valid @RequestBody AddToCartRequest request) {
        log.info("POST /api/cart/add - Request: {}", request);

        try {
            CartResponse cartResponse = cartService.addToCart(request);
            return ResponseEntity.ok(ApiResponse.<CartResponse>builder()
                    .result(cartResponse)
                    .message("Product added to cart successfully")
                    .build());
        } catch (Exception e) {
            log.error("Error adding to cart", e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.<CartResponse>builder()
                            .message("Error: " + e.getMessage())
                            .build());
        }
    }

    @GetMapping
    public ResponseEntity<ApiResponse<CartResponse>> getCart() {
        try {
            return ResponseEntity.ok(ApiResponse.<CartResponse>builder()
                    .result(cartService.getCart())
                    .build());
        } catch (Exception e) {
            log.error("Error getting cart", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.<CartResponse>builder()
                            .message("Error: " + e.getMessage())
                            .build());
        }
    }

    @PutMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<CartResponse>> updateCartItem(
            @PathVariable Long itemId,
            @RequestParam Integer quantity) {
        try {
            return ResponseEntity.ok(ApiResponse.<CartResponse>builder()
                    .result(cartService.updateCartItem(itemId, quantity))
                    .build());
        } catch (Exception e) {
            log.error("Error updating cart item", e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.<CartResponse>builder()
                            .message("Error: " + e.getMessage())
                            .build());
        }
    }

    @DeleteMapping("/items/{itemId}")
    public ResponseEntity<ApiResponse<CartResponse>> removeFromCart(@PathVariable Long itemId) {
        try {
            return ResponseEntity.ok(ApiResponse.<CartResponse>builder()
                    .result(cartService.removeFromCart(itemId))
                    .message("Item removed from cart")
                    .build());
        } catch (Exception e) {
            log.error("Error removing from cart", e);
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.<CartResponse>builder()
                            .message("Error: " + e.getMessage())
                            .build());
        }
    }

    @DeleteMapping("/clear")
    public ResponseEntity<ApiResponse<Void>> clearCart() {
        try {
            cartService.clearCart();
            return ResponseEntity.ok(ApiResponse.<Void>builder()
                    .message("Cart cleared successfully")
                    .build());
        } catch (Exception e) {
            log.error("Error clearing cart", e);
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.<Void>builder()
                            .message("Error: " + e.getMessage())
                            .build());
        }
    }
}