package com.vinicius.ecoadmin.repository;

import com.vinicius.ecoadmin.models.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserId(Long userId);

    @Query("SELECT DISTINCT o FROM Order o JOIN FETCH o.productList pl JOIN FETCH pl.product")
    List<Order> findAllOrderWithItems();

    @Query("SELECT o FROM Order o JOIN FETCH o.productList pl JOIN FETCH pl.product WHERE o.id = :id")
    Optional<Order> findOrderByIdWithItems(Long id);

    @Query("SELECT o FROM Order o JOIN FETCH o.productList pl JOIN FETCH pl.product " +
            "WHERE o.totalAmount > :threshold ORDER BY o.orderDate DESC")
    List<Order> findHighvalueOrders(@Param("threshold") BigDecimal threshold);

}
