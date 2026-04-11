package com.example.demo.service;

import com.example.demo.dto.request.ProductRequest;
import com.example.demo.dto.response.ProductDetailResponse;
import com.example.demo.dto.response.ProductPageResponse;
import com.example.demo.dto.response.ReviewResponse;
import com.example.demo.entity.Danhmuc;
import com.example.demo.entity.Product;
import com.example.demo.repository.DanhmucRepository;
import com.example.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@FieldDefaults(level = lombok.AccessLevel.PRIVATE, makeFinal = true)
public class ProductService {

    ProductRepository productRepository;
    DanhmucRepository danhmucRepository;
    ReviewService reviewService;

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    public Product createProduct(ProductRequest productRequest) {
        Danhmuc danhmuc = null;
        if (productRequest.getDanhmucId() != null) {
            danhmuc = danhmucRepository.findById(productRequest.getDanhmucId())
                    .orElseThrow(() -> new RuntimeException("Category not found"));
        }

        Product product = new Product();
        product.setName(productRequest.getName());
        product.setPrice(productRequest.getPrice());
        product.setDanhmuc(danhmuc);
        product.setDescription(productRequest.getDescription());
        product.setCreatedAt(LocalDateTime.now());
        product.setImageUrl(productRequest.getImageUrl());
        product.setStatus("ACTIVE");
        productRepository.save(product);
        return product;
    }

    public Product deleteProduct(Long id) {
        productRepository.deleteById(id);
        return null;
    }

    public Product updateProduct(Long id, ProductRequest updatedProduct) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        if (updatedProduct.getDanhmucId() != null) {
            Danhmuc danhmuc = danhmucRepository.findById(updatedProduct.getDanhmucId())
                    .orElseThrow(() -> new RuntimeException("Category not found with id: " + updatedProduct.getDanhmucId()));
            product.setDanhmuc(danhmuc);
        }

        product.setName(updatedProduct.getName());
        product.setPrice(updatedProduct.getPrice());
        product.setDescription(updatedProduct.getDescription());
        product.setImageUrl(updatedProduct.getImageUrl());
        productRepository.save(product);
        return product;
    }

    // Search
    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return productRepository.findAll();
        }
        return productRepository.findByNameContainingIgnoreCase(keyword.trim());
    }

    public List<Product> searchProductsAdmin(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return productRepository.findAll();
        }
        return productRepository.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
                keyword.trim(),
                keyword.trim()
        );
    }

    // Pagination and Sorting
    public ProductPageResponse getProductsWithPagination(int page, int size, String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productPage = productRepository.findAll(pageable);

        return buildPageResponse(productPage);
    }

    public ProductPageResponse searchProductsWithPagination(String keyword, int page, int size,
                                                            String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Product> productPage;
        if (keyword == null || keyword.trim().isEmpty()) {
            productPage = productRepository.findAll(pageable);
        } else {
            productPage = productRepository.searchProducts(keyword.trim(), pageable);
        }

        return buildPageResponse(productPage);
    }

    public ProductPageResponse getProductsByCategoryWithPagination(Long categoryId, int page, int size,
                                                                   String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productPage = productRepository.findByCategoryId(categoryId, pageable);

        return buildPageResponse(productPage);
    }

    public ProductPageResponse searchProductsByCategoryWithPagination(Long categoryId, String keyword,
                                                                      int page, int size,
                                                                      String sortBy, String sortDir) {
        Sort sort = sortDir.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Page<Product> productPage = productRepository.searchProductsByCategory(categoryId, keyword.trim(), pageable);

        return buildPageResponse(productPage);
    }

    private ProductPageResponse buildPageResponse(Page<Product> productPage) {
        return ProductPageResponse.builder()
                .products(productPage.getContent())
                .currentPage(productPage.getNumber())
                .totalPages(productPage.getTotalPages())
                .totalElements(productPage.getTotalElements())
                .pageSize(productPage.getSize())
                .hasNext(productPage.hasNext())
                .hasPrevious(productPage.hasPrevious())
                .build();
    }

    public ProductDetailResponse getProductDetail(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        List<ReviewResponse> reviews = reviewService.getProductReviews(id);
        Double avgRating = reviewService.getAverageRating(id);
        Long reviewCount = reviewService.getReviewCount(id);

        return ProductDetailResponse.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .imageUrl(product.getImageUrl())
                .categoryName(product.getDanhmuc() != null ? product.getDanhmuc().getName() : "Uncategorized")
                .categoryId(product.getDanhmuc() != null ? product.getDanhmuc().getId() : null)
                .averageRating(avgRating)
                .reviewCount(reviewCount)
                .reviews(reviews)
                .build();
    }
}
