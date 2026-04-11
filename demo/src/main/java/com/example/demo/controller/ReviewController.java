package com.example.demo.controller;

import com.example.demo.dto.request.ApiResponse;
import com.example.demo.dto.request.ReviewRequest;
import com.example.demo.dto.response.ReviewResponse;
import com.example.demo.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class ReviewController {

    ReviewService reviewService;

    @PostMapping
    public ApiResponse<ReviewResponse> createReview(
            @Valid @RequestBody ReviewRequest request,
            Authentication authentication) {
        String username = authentication.getName();
        ReviewResponse review = reviewService.createReview(username, request);

        return ApiResponse.<ReviewResponse>builder()
                .code(0)
                .message("Review created successfully")
                .result(review)
                .build();
    }

    @GetMapping("/product/{productId}")
    public ApiResponse<List<ReviewResponse>> getProductReviews(@PathVariable Long productId) {
        List<ReviewResponse> reviews = reviewService.getProductReviews(productId);

        return ApiResponse.<List<ReviewResponse>>builder()
                .code(0)
                .result(reviews)
                .build();
    }

    @GetMapping("/can-review")
    public ApiResponse<Boolean> canReview(
            @RequestParam Long orderId,
            @RequestParam Long productId,
            Authentication authentication) {
        String username = authentication.getName();
        boolean canReview = reviewService.canReviewProduct(username, orderId, productId);

        return ApiResponse.<Boolean>builder()
                .code(0)
                .result(canReview)
                .build();
    }
}