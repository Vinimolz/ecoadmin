package com.vinicius.ecoadmin.service;

import com.vinicius.ecoadmin.dto.CreateOrderDTO;
import com.vinicius.ecoadmin.dto.CreateOrderItemDTO;
import com.vinicius.ecoadmin.dto.OrderDTO;
import com.vinicius.ecoadmin.exceptions.InsufficientStockException;
import com.vinicius.ecoadmin.exceptions.ResourceNotFoundException;
import com.vinicius.ecoadmin.models.Order;
import com.vinicius.ecoadmin.models.OrderItem;
import com.vinicius.ecoadmin.models.OrderStatus;
import com.vinicius.ecoadmin.models.Product;
import com.vinicius.ecoadmin.models.User;
import com.vinicius.ecoadmin.repository.OrderRepository;
import com.vinicius.ecoadmin.repository.ProductRepository;
import com.vinicius.ecoadmin.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock
    private OrderRepository orderRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_SuccessfulPurchase_ReturnsOrderDTO() {
        // ARRANGE
        Long userId = 1L;
        Long productId = 100L;

        User mockUser = new User("Vinicius", "myemail@gmail.com");
        mockUser.setId(userId);

        Product mockProduct = new Product("Laptop", BigDecimal.valueOf(1000.00), 5);
        mockProduct.setId(productId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(productRepository.findByIdWithLock(productId)).thenReturn(Optional.of(mockProduct));

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order savedOrder = invocation.getArgument(0);
            savedOrder.setId(500L);
            return savedOrder;
        });

        CreateOrderItemDTO itemDTO = new CreateOrderItemDTO(productId, 2);
        CreateOrderDTO orderDTO = new CreateOrderDTO(userId, List.of(itemDTO));

        // ACT
        OrderDTO result = orderService.createOrder(orderDTO);

        // ASSERT
        assertNotNull(result);

        assertEquals(500L, result.id());

        assertEquals(BigDecimal.valueOf(2000.0), result.totalAmount());

        assertEquals(3, mockProduct.getQuantityInStock());

        verify(userRepository, times(1)).findById(userId);
        verify(productRepository, times(1)).findByIdWithLock(productId);
        verify(orderRepository, times(1)).save(any(Order.class));

    }

    @Test
    void createOrder_ThrowsResourceNotFoundException_whenUserNotFound() {
        var orderDTO = new CreateOrderDTO(99L, List.of());

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> orderService.createOrder(orderDTO));

        assertEquals("No such user found with ID: 99", ex.getMessage());

        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_ThrowsException_WhenInsufficientStock() {
        Long userId = 1L;
        Long productId = 100L;

        var mockUser = new User("Vnicius", "myemail@gmail.com");
        mockUser.setId(userId);

        var mockProduct = new Product("keybord", BigDecimal.valueOf(1000.00), 1);
        mockProduct.setId(productId);

        when(userRepository.findById(userId)).thenReturn(Optional.of(mockUser));
        when(productRepository.findByIdWithLock(productId)).thenReturn(Optional.of(mockProduct));

        CreateOrderItemDTO itemDTO = new CreateOrderItemDTO(productId, 2);
        CreateOrderDTO orderDTO = new CreateOrderDTO(userId, List.of(itemDTO));

        InsufficientStockException ex = assertThrows(
                com.vinicius.ecoadmin.exceptions.InsufficientStockException.class,
                () -> orderService.createOrder(orderDTO));

        assertTrue(ex.getMessage().contains("Not enough items in stock"));

        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void cancelOrder_shouldThrowInvalidOrderStateException_whenOrderIsDelivered() {
        User mockUser = new User("Vinicius", "myemail@gmail.com");
        Order mockOrder = new Order(mockUser, LocalDateTime.now());

        mockOrder.setId(1L);
        mockOrder.setOrderStatus(OrderStatus.DELIVERED);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(mockOrder));

        assertThrows(
                com.vinicius.ecoadmin.exceptions.InvalidOrderStateException.class,
                () -> orderService.cancelOrder(1L));

        verify(orderRepository, never()).save(any(Order.class));

    }

    @Test
    void cancelOrder_shouldReturnOrderDTO_whenRequestIsValid() {
        // ARRANGE
        User mockUser = new User("Vinicius", "theemail@gmail.com");

        Order mockOrder = new Order(mockUser, LocalDateTime.now());
        mockOrder.setId(1L);

        Product mockProduct = new Product("Laptop", BigDecimal.valueOf(1000.00), 5);
        mockProduct.setId(500L);

        OrderItem mockItem = new OrderItem(
                2,
                mockProduct.getCurrentPrice(),
                mockOrder,
                mockProduct);
        mockOrder.addToProductList(mockItem);

        when(orderRepository.findById(1L)).thenReturn(Optional.of(mockOrder));

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // ACT
        OrderDTO result = orderService.cancelOrder(1L);

        // ASSERT
        assertNotNull(result);

        assertEquals(OrderStatus.CANCELLED, result.orderStatus());

        assertEquals(7, mockProduct.getQuantityInStock());

        verify(productRepository, times(1)).save(mockProduct);

        verify(orderRepository, times(1)).save(any(Order.class));
    }
}
