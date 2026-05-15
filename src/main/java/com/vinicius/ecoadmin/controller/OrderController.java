package com.vinicius.ecoadmin.controller;

import com.vinicius.ecoadmin.dto.CreateOrderDTO;
import com.vinicius.ecoadmin.dto.OrderDTO;
import com.vinicius.ecoadmin.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/order")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping()
    public ResponseEntity<OrderDTO> createOrder(@Valid @RequestBody CreateOrderDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(dto));
    }

    @GetMapping()
    public List<OrderDTO> getAllOrders() {
        return orderService.getAllOrders();
    }

    @GetMapping("/optimized")
    public List<OrderDTO> getAllOrdersOptimized() {
        return orderService.getAllOrdersWithItems();
    }

    @GetMapping("/{id}")
    public OrderDTO getOrderById(@PathVariable("id") Long orderId) {
        return orderService.getOrderById(orderId);
    }

    @GetMapping("/report/high-value")
    public ResponseEntity<List<OrderDTO>> getHighValueOrders(@RequestParam BigDecimal threshold) {
        return ResponseEntity.ok(orderService.getHighValueOrders(threshold));
    }

    @PatchMapping("/{id}/cancel")
    public ResponseEntity<OrderDTO> cancelOrder(@PathVariable("id") Long orderId) {

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(orderService.cancelOrder(orderId));
    }
}
