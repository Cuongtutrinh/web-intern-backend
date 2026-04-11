package com.example.demo.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductDetailResponse {
    Long id;
    String name;
    String description;
    BigDecimal price;
    String imageUrl;
    String categoryName;
    Long categoryId;
    Double averageRating;
    Long reviewCount;
    List<ReviewResponse> reviews;
}