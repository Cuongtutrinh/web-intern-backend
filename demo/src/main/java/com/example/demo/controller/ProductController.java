package com.example.demo.controller;

import com.example.demo.dto.request.ApiResponse;
import com.example.demo.dto.request.ProductRequest;
import com.example.demo.dto.response.ProductDetailResponse;
import com.example.demo.dto.response.ProductPageResponse;
import com.example.demo.entity.Product;
import com.example.demo.service.CloudinaryService;
import com.example.demo.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
@Slf4j
public class ProductController {

    ProductService productService;
    CloudinaryService cloudinaryService;

    @GetMapping
    ApiResponse<List<Product>> getAllProducts() {
        ApiResponse<List<Product>> apiResponse = new ApiResponse<>();
        apiResponse.setResult(productService.getAllProducts());
        return apiResponse;
    }

    @GetMapping("{id}")
    ApiResponse<Product> getProductById(@PathVariable Long id) {
        ApiResponse<Product> apiResponse = new ApiResponse<>();
        apiResponse.setResult(productService.findById(id));
        return apiResponse;
    }

    @PostMapping("/createProduct")
    ApiResponse<Product> createProduct(
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("price") BigDecimal price,
            @RequestParam(value = "danhmucId", required = false) Long danhmucId,
            @RequestParam(value = "image", required = false) MultipartFile image) {

        ApiResponse<Product> apiResponse = new ApiResponse<>();

        try {
            if (image != null && !image.isEmpty() && !cloudinaryService.isValidImage(image)) {
                throw new IllegalArgumentException("Invalid image file. Please upload JPG, PNG, or GIF under 10MB");
            }

            ProductRequest productRequest = ProductRequest.builder()
                    .name(name)
                    .description(description)
                    .price(price)
                    .danhmucId(danhmucId)
                    .build();

            if (image != null && !image.isEmpty()) {
                String imageUrl = cloudinaryService.uploadImage(image);
                productRequest.setImageUrl(imageUrl);
                log.info("Product image uploaded: {}", imageUrl);
            }

            apiResponse.setResult(productService.createProduct(productRequest));
            log.info("Product created successfully: {}", name);

        } catch (IOException e) {
            log.error("Failed to upload image", e);
            apiResponse.setCode(500);
            apiResponse.setMessage("Failed to upload image: " + e.getMessage());
        } catch (Exception e) {
            log.error("Failed to create product", e);
            apiResponse.setCode(500);
            apiResponse.setMessage("Failed to create product: " + e.getMessage());
        }

        return apiResponse;
    }

    @PutMapping("/updateProduct/{id}")
    ApiResponse<Product> updateProduct(
            @PathVariable Long id,
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("price") BigDecimal price,
            @RequestParam(value = "danhmucId", required = false) Long danhmucId,
            @RequestParam(value = "image", required = false) MultipartFile image,
            @RequestParam(value = "currentImageUrl", required = false) String currentImageUrl) {

        ApiResponse<Product> apiResponse = new ApiResponse<>();

        try {
            if (image != null && !image.isEmpty() && !cloudinaryService.isValidImage(image)) {
                throw new IllegalArgumentException("Invalid image file. Please upload JPG, PNG, or GIF under 10MB");
            }

            ProductRequest productRequest = ProductRequest.builder()
                    .name(name)
                    .description(description)
                    .price(price)
                    .danhmucId(danhmucId)
                    .build();

            if (image != null && !image.isEmpty()) {
                if (currentImageUrl != null && !currentImageUrl.isEmpty()) {
                    cloudinaryService.deleteImage(currentImageUrl);
                    log.info("Old image deleted: {}", currentImageUrl);
                }
                String imageUrl = cloudinaryService.uploadImage(image);
                productRequest.setImageUrl(imageUrl);
                log.info("New image uploaded: {}", imageUrl);
            } else {
                productRequest.setImageUrl(currentImageUrl);
            }

            apiResponse.setResult(productService.updateProduct(id, productRequest));
            log.info("Product updated successfully: ID {}", id);

        } catch (IOException e) {
            log.error("Failed to upload/delete image", e);
            apiResponse.setCode(500);
            apiResponse.setMessage("Failed to process image: " + e.getMessage());
        } catch (Exception e) {
            log.error("Failed to update product", e);
            apiResponse.setCode(500);
            apiResponse.setMessage("Failed to update product: " + e.getMessage());
        }

        return apiResponse;
    }

    @DeleteMapping("/deleteProduct/{id}")
    ApiResponse<Product> deleteProduct(@PathVariable Long id) {
        ApiResponse<Product> apiResponse = new ApiResponse<>();

        try {
            // Get product to delete its image
            Product product = productService.findById(id);
            if (product != null && product.getImageUrl() != null) {
                cloudinaryService.deleteImage(product.getImageUrl());
                log.info("Product image deleted: {}", product.getImageUrl());
            }

            apiResponse.setResult(productService.deleteProduct(id));
            log.info("Product deleted successfully: ID {}", id);

        } catch (Exception e) {
            log.error("Failed to delete product", e);
            apiResponse.setCode(500);
            apiResponse.setMessage("Failed to delete product: " + e.getMessage());
        }

        return apiResponse;
    }

    @GetMapping("/search")
    ApiResponse<List<Product>> searchProducts(@RequestParam(required = false) String keyword) {
        ApiResponse<List<Product>> apiResponse = new ApiResponse<>();
        apiResponse.setResult(productService.searchProducts(keyword));
        return apiResponse;
    }

    @GetMapping("/admin/search")
    ApiResponse<List<Product>> searchProductsAdmin(@RequestParam(required = false) String keyword) {
        ApiResponse<List<Product>> apiResponse = new ApiResponse<>();
        apiResponse.setResult(productService.searchProductsAdmin(keyword));
        return apiResponse;
    }

    // PAGINATION ENDPOINTS

    @GetMapping("/paginated")
    ApiResponse<ProductPageResponse> getProductsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        ApiResponse<ProductPageResponse> apiResponse = new ApiResponse<>();
        apiResponse.setResult(productService.getProductsWithPagination(page, size, sortBy, sortDir));
        return apiResponse;
    }

    @GetMapping("/paginated/search")
    ApiResponse<ProductPageResponse> searchProductsPaginated(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        ApiResponse<ProductPageResponse> apiResponse = new ApiResponse<>();

        ProductPageResponse result;
        if (categoryId != null && keyword != null && !keyword.trim().isEmpty()) {
            result = productService.searchProductsByCategoryWithPagination(
                    categoryId, keyword, page, size, sortBy, sortDir);
        } else if (categoryId != null) {
            result = productService.getProductsByCategoryWithPagination(
                    categoryId, page, size, sortBy, sortDir);
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            result = productService.searchProductsWithPagination(
                    keyword, page, size, sortBy, sortDir);
        } else {
            result = productService.getProductsWithPagination(page, size, sortBy, sortDir);
        }

        apiResponse.setResult(result);
        return apiResponse;
    }

    @GetMapping("/detail/{id}")
    ApiResponse<ProductDetailResponse> getProductDetail(@PathVariable Long id) {
        ApiResponse<ProductDetailResponse> apiResponse = new ApiResponse<>();
        apiResponse.setResult(productService.getProductDetail(id));
        return apiResponse;
    }
}
