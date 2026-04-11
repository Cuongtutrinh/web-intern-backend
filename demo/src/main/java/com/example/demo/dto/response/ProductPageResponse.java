package com.example.demo.dto.response;

import com.example.demo.entity.Product;
import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ProductPageResponse {
    List<Product> products;
    int currentPage;
    int totalPages;
    long totalElements;
    int pageSize;
    boolean hasNext;
    boolean hasPrevious;
}