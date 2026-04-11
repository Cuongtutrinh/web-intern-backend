package com.example.demo.controller;

import com.example.demo.dto.request.ApiResponse;
import com.example.demo.dto.response.ProductSalesStatusResponse;
import com.example.demo.dto.response.StatisticsOverviewResponse;
import com.example.demo.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/statistics")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @GetMapping("/overview")
    public ResponseEntity<ApiResponse<StatisticsOverviewResponse>> getOverviewStatistics() {
        StatisticsOverviewResponse statistics = statisticsService.getOverviewStatistics();
        return ResponseEntity.ok(ApiResponse.<StatisticsOverviewResponse>builder()
                .code(1000)
                .message("Success")
                .result(statistics)
                .build());
    }

    @GetMapping("/revenue-by-month")
    public ResponseEntity<ApiResponse<List<Double>>> getRevenueByMonth(
            @RequestParam(defaultValue = "2026") int year) {
        List<Double> monthlyRevenue = statisticsService.getAverageRevenueByMonth(year);
        return ResponseEntity.ok(ApiResponse.<List<Double>>builder()
                .code(1000)
                .message("Success")
                .result(monthlyRevenue)
                .build());
    }

    @GetMapping("/product-sales-status")
    public ResponseEntity<ApiResponse<ProductSalesStatusResponse>> getProductSalesStatus() {
        ProductSalesStatusResponse status = statisticsService.getProductSalesStatus();
        return ResponseEntity.ok(ApiResponse.<ProductSalesStatusResponse>builder()
                .code(1000)
                .message("Success")
                .result(status)
                .build());
    }
}
