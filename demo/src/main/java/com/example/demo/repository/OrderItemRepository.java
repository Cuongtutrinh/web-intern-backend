package com.example.demo.repository;

import com.example.demo.entity.OrderItem;
import com.example.demo.enums.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    @Query("SELECT SUM(oi.quantity) FROM OrderItem oi " +
            "WHERE oi.order.status IN :statuses")
    Long sumQuantityByOrderStatusIn(@Param("statuses") List<OrderStatus> statuses);

    @Query("SELECT SUM(oi.quantity) FROM OrderItem oi " +
            "WHERE oi.order.status = :status")
    Long sumQuantityByOrderStatus(@Param("status") OrderStatus status);
}