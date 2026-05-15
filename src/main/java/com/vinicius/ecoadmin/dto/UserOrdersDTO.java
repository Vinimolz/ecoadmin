package com.vinicius.ecoadmin.dto;

import java.util.List;

public record UserOrdersDTO(
        Long userId,
        String userName,
        List<OrderDTO> orders
) {
}
