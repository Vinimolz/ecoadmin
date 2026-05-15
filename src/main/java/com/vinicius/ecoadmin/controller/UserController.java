package com.vinicius.ecoadmin.controller;

import com.vinicius.ecoadmin.dto.CreateUserDTO;
import com.vinicius.ecoadmin.dto.OrderDTO;
import com.vinicius.ecoadmin.dto.UserDTO;
import com.vinicius.ecoadmin.dto.UserRevenueDTO;
import com.vinicius.ecoadmin.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping()
    public List<UserDTO> getAllUsers() {
        return userService.getAllUsers();
    }

    @GetMapping("/{userId}/orders")
    public List<OrderDTO> getUserOrders(@PathVariable("userId") Long userId) {
        return userService.getUserOrderById(userId);
    }

    @PostMapping()
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody CreateUserDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable("id") Long userId) {
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/report/revenue")
    public List<UserRevenueDTO> getRevenuePerUser() {
        return userService.getRevenuePerUser();
    }
}
