package com.vinicius.ecoadmin.dto;

import com.vinicius.ecoadmin.models.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderDTO(
        Long id,
        BigDecimal totalAmount,
        LocalDateTime orderDate,
        OrderStatus orderStatus,
        List<OrderItemDTO> items
) {}
