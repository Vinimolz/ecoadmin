package com.vinicius.ecoadmin.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;

public record CreateUserDTO(
        @NotBlank(message = "User must have name")
        String name,
        @NotBlank(message = "User must have a valid email")
        @Email(message = "Must be a valid email")
        String email
) {
}
