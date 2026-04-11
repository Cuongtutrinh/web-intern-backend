package com.example.demo.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE)
public class ProductRequest {
    Long id;

    @NotBlank(message = "Ten khong duoc de trong")
    String name;

    @NotBlank(message = "Khong duoc de trong")
    String description;

    @NotBlank(message = "Gia khong duoc de trong")
    BigDecimal price;

    LocalDateTime createdAt;

    String imageUrl;

    String status;

    Long danhmucId;
}
