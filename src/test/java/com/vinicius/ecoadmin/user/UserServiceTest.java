package com.vinicius.ecoadmin.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import com.vinicius.ecoadmin.exceptions.DuplicatedResourceException;
import com.vinicius.ecoadmin.exceptions.ResourceNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.vinicius.ecoadmin.dto.CreateUserDTO;
import com.vinicius.ecoadmin.dto.UserDTO;
import com.vinicius.ecoadmin.models.User;
import com.vinicius.ecoadmin.repository.UserRepository;
import com.vinicius.ecoadmin.service.UserService;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void createUser_SuccessfulCreatetion_ShouldReturnUserDTO() {
        // ARRANGE
        CreateUserDTO createUserDTO = new CreateUserDTO("Vinicius", "theemail@gmail.com");

        when(userRepository.existsByEmail(createUserDTO.email())).thenReturn(false);

        User mockSavedUser = new User("Vinicius", "vini@gmail.com");
        mockSavedUser.setId(100L); // Give it a fake ID from the "database"

        when(userRepository.save(any(User.class))).thenReturn(mockSavedUser);

        // ACT
        UserDTO result = userService.createUser(createUserDTO);

        // ASSERT
        assertNotNull(result);
        assertEquals(100L, result.id());
        verify(userRepository, times(1)).existsByEmail("theemail@gmail.com");
        verify(userRepository, times(1)).save(any(User.class));

    }

    @Test
    void createUser_ThrowsDuplicatedResourceException_WhenEmailAlreadyInUse() {
        // ARRANGE
        CreateUserDTO createUserDTO = new CreateUserDTO("Vinicius", "theemail@gmail.com");

        when(userRepository.existsByEmail(createUserDTO.email())).thenReturn(true);

        // ACT
        DuplicatedResourceException ex = assertThrows(
                DuplicatedResourceException.class,
                () -> userService.createUser(createUserDTO));

        // ASSERT
        assertEquals("Email already in use: " + createUserDTO.email(), ex.getMessage());

        verify(userRepository, times(1)).existsByEmail(createUserDTO.email());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void deleteUser_ThrowsResourceNotFoundException_WhenUserDoesNotExists() {
        Long userId = 1L;

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        ResourceNotFoundException ex = assertThrows(
                ResourceNotFoundException.class,
                () -> userService.deleteUser(userId));

        // ASSERT
        assertEquals("No such user with id: " + userId, ex.getMessage());

        verify(userRepository, never()).delete(any(User.class));
    }

    @Test
    void getUserById_SuccessfulFetch_ShouldReturnUserDTO() {

    }
}
