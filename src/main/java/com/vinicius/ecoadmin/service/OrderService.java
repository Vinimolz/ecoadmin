package com.vinicius.ecoadmin.service;

import com.vinicius.ecoadmin.dto.CreateOrderDTO;
import com.vinicius.ecoadmin.dto.CreateOrderItemDTO;
import com.vinicius.ecoadmin.dto.OrderDTO;
import com.vinicius.ecoadmin.dto.OrderItemDTO;
import com.vinicius.ecoadmin.exceptions.InsufficientStockException;
import com.vinicius.ecoadmin.exceptions.InvalidOrderStateException;
import com.vinicius.ecoadmin.exceptions.ResourceNotFoundException;
import com.vinicius.ecoadmin.models.*;
import com.vinicius.ecoadmin.repository.OrderRepository;
import com.vinicius.ecoadmin.repository.ProductRepository;
import com.vinicius.ecoadmin.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            UserRepository userRepository,
            ProductRepository productRepository) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderDTO createOrder(CreateOrderDTO dto) {
        User user = userRepository.findById(dto.userId())
                .orElseThrow(() -> new ResourceNotFoundException("No such user found with ID: " + dto.userId()));

        Order order = new Order(user, LocalDateTime.now());
        BigDecimal runningTotal = BigDecimal.ZERO;
        for (CreateOrderItemDTO createOrderItemDTO : dto.orderItems()) {
            Product product = productRepository.findByIdWithLock(createOrderItemDTO.itemId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Not such item found with ID: " + createOrderItemDTO.itemId()));

            int itemQuantity = createOrderItemDTO.quantity();

            if (product.getQuantityInStock() < itemQuantity) {

                throw new InsufficientStockException("Not enough items in stock for product ID:" + product.getId()
                        + "Requested: " + itemQuantity + ", Available: " + product.getQuantityInStock());

            } else {
                product.setQuantityInStock(product.getQuantityInStock() - itemQuantity);

                BigDecimal priceAtPurchase = product.getCurrentPrice();

                OrderItem orderItem = new OrderItem(itemQuantity, priceAtPurchase, order, product);

                order.addToProductList(orderItem);

                runningTotal = runningTotal.add(priceAtPurchase.multiply(BigDecimal.valueOf(itemQuantity)));
            }
        }

        order.setTotalAmount(runningTotal);

        return convertToDTO(orderRepository.save(order));
    }

    public List<OrderDTO> getAllOrders() {
        return convertListToDTO(orderRepository.findAll());
    }

    public List<OrderDTO> getAllOrdersWithItems() {
        return convertListToDTO(orderRepository.findAllOrderWithItems());
    }

    public OrderDTO getOrderById(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("No such order was found with Id: " + orderId));

        return convertToDTO(order);
    }

    @Transactional
    public OrderDTO cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("No such order was found with Id: " + orderId));

        if (order.getOrderStatus() == OrderStatus.DELIVERED ||
                order.getOrderStatus() == OrderStatus.SHIPPED ||
                order.getOrderStatus() == OrderStatus.CANCELLED) {

            throw new InvalidOrderStateException(
                    "Cannot cancel order " + orderId + ". Current status: " + order.getOrderStatus());
        }

        order.setOrderStatus(OrderStatus.CANCELLED);

        for (OrderItem orderItem : order.getProductList()) {
            Product product = orderItem.getProduct();
            product.setQuantityInStock(product.getQuantityInStock() + orderItem.getQuantity());
            productRepository.save(product);
        }

        return convertToDTO(orderRepository.save(order));
    }

    public List<OrderDTO> getHighValueOrders(BigDecimal threshold) {
        List<Order> orders = orderRepository.findHighvalueOrders(threshold);
        return convertListToDTO(orders);
    }

    private List<OrderDTO> convertListToDTO(List<Order> orders) {
        return orders.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private OrderDTO convertToDTO(Order order) {
        return new OrderDTO(
                order.getId(),
                order.getTotalAmount(),
                order.getOrderDate(),
                order.getOrderStatus(),
                convertItemListToDTO(order.getProductList()));
    }

    private List<OrderItemDTO> convertItemListToDTO(List<OrderItem> items) {
        return items.stream()
                .map(item -> new OrderItemDTO(
                        item.getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getPriceAtPurchase()))
                .collect(Collectors.toList());
    }
}
