package com.example.demo.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsOverviewResponse {
    private Integer totalOrders;

    private Integer paidOrders;

    private Integer totalProductsSold;

    private Double totalRevenue;

    private Double avgOrderValue;

    private Double cancellationRate;

    private Integer totalProducts;
}
