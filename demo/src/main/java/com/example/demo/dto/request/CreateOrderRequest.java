package com.example.demo.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {
    @NotEmpty(message = "Cart item IDs are required")
    private List<Long> cartItemIds;

    @NotNull(message = "Address ID is required")
    private Long addressId;

    private String note;
}