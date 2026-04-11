package com.example.demo.service;

import com.example.demo.dto.response.ProductSalesStatusResponse;
import com.example.demo.dto.response.StatisticsOverviewResponse;
import com.example.demo.enums.OrderStatus;
import com.example.demo.enums.PaymentStatus;
import com.example.demo.repository.OrderItemRepository;
import com.example.demo.repository.OrderRepository;
import com.example.demo.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StatisticsService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;

    public StatisticsOverviewResponse getOverviewStatistics() {
        Long totalOrders = orderRepository.count();

        Long paidOrders = orderRepository.countByPaymentStatus(PaymentStatus.PAID);

        Long totalProductsSold = orderItemRepository.sumQuantityByOrderStatusIn(
                List.of(OrderStatus.DELIVERED, OrderStatus.SHIPPING, OrderStatus.CONFIRMED)
        );
        if (totalProductsSold == null) {
            totalProductsSold = 0L;
        }

        BigDecimal totalRevenue = orderRepository.sumTotalPriceByPaymentStatus(PaymentStatus.PAID);
        if (totalRevenue == null) {
            totalRevenue = BigDecimal.ZERO;
        }

        Double avgOrderValue = 0.0;
        if (paidOrders > 0) {
            avgOrderValue = totalRevenue.doubleValue() / paidOrders;
        }

        Long cancelledOrders = orderRepository.countByStatus(OrderStatus.CANCELLED);
        Double cancellationRate = 0.0;
        if (totalOrders > 0) {
            cancellationRate = (cancelledOrders.doubleValue() / totalOrders.doubleValue()) * 100;
        }

        Long totalProducts = productRepository.count();

        return StatisticsOverviewResponse.builder()
                .totalOrders(totalOrders.intValue())
                .paidOrders(paidOrders.intValue())
                .totalProductsSold(totalProductsSold.intValue())
                .totalRevenue(totalRevenue.doubleValue())
                .avgOrderValue(avgOrderValue)
                .cancellationRate(cancellationRate)
                .totalProducts(totalProducts.intValue())
                .build();
    }

    public List<Double> getAverageRevenueByMonth(int year) {
        List<Double> monthlyAverages = new ArrayList<>();

        for (int month = 1; month <= 12; month++) {
            BigDecimal avgRevenue = orderRepository.getAverageRevenueByMonthAndYear(
                    month, year, PaymentStatus.PAID
            );

            if (avgRevenue == null) {
                monthlyAverages.add(0.0);
            } else {
                monthlyAverages.add(avgRevenue.doubleValue());
            }
        }

        return monthlyAverages;
    }

    public ProductSalesStatusResponse getProductSalesStatus() {
        Long soldCount = orderItemRepository.sumQuantityByOrderStatusIn(
                List.of(OrderStatus.DELIVERED, OrderStatus.SHIPPING, OrderStatus.CONFIRMED)
        );
        if (soldCount == null) {
            soldCount = 0L;
        }

        Long cancelledCount = orderItemRepository.sumQuantityByOrderStatus(OrderStatus.CANCELLED);
        if (cancelledCount == null) {
            cancelledCount = 0L;
        }

        return ProductSalesStatusResponse.builder()
                .soldCount(soldCount.intValue())
                .cancelledCount(cancelledCount.intValue())
                .build();
    }
}
