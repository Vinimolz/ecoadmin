package com.vinicius.ecoadmin.service;

import com.vinicius.ecoadmin.dto.CreateUserDTO;
import com.vinicius.ecoadmin.dto.OrderDTO;
import com.vinicius.ecoadmin.dto.OrderItemDTO;
import com.vinicius.ecoadmin.dto.UserDTO;
import com.vinicius.ecoadmin.dto.UserRevenueDTO;
import com.vinicius.ecoadmin.exceptions.DuplicatedResourceException;
import com.vinicius.ecoadmin.exceptions.ResourceNotFoundException;
import com.vinicius.ecoadmin.models.Order;
import com.vinicius.ecoadmin.models.User;
import com.vinicius.ecoadmin.repository.OrderRepository;
import com.vinicius.ecoadmin.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public UserService(UserRepository userRepository, OrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    public List<UserDTO> getAllUsers() {
        return convertListToDTO(userRepository.findAll());
    }

    public UserDTO createUser(CreateUserDTO dto) {
        if (userRepository.existsByEmail(dto.email())) {
            throw new DuplicatedResourceException("Email already in use: " + dto.email());
        }

        User savedUser = userRepository.save(new User(dto.name(), dto.email()));
        return convertToDTO(savedUser);
    }

    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No such user with id: " + userId));
        userRepository.delete(user);
    }

    public List<OrderDTO> getUserOrderById(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("No such user with id: " + userId));

        return convertOrdersToDTO(orderRepository.findByUserId(userId));
    }

    public List<UserRevenueDTO> getRevenuePerUser() {
        return userRepository.findRevenuePerUser();
    }

    private UserDTO convertToDTO(User user) {
        return new UserDTO(user.getId(), user.getName(), user.getEmail());
    }

    private List<UserDTO> convertListToDTO(List<User> userList) {
        return userList.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private OrderDTO convertOrderToDTO(Order order) {
        List<OrderItemDTO> items = order.getProductList().stream()
                .map(item -> new OrderItemDTO(
                        item.getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getPriceAtPurchase()

                )).collect(Collectors.toList());

        return new OrderDTO(order.getId(), order.getTotalAmount(), order.getOrderDate(), order.getOrderStatus(), items);
    }

    private List<OrderDTO> convertOrdersToDTO(List<Order> orders) {
        return orders.stream()
                .map(this::convertOrderToDTO)
                .collect(Collectors.toList());
    }
}
