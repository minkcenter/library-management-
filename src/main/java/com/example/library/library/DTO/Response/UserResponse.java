package com.example.library.library.DTO.Response;

import java.time.LocalDate;

public record UserResponse(
        Long id,
        String username,
        String fullName,
        LocalDate dateOfBirth
) {
}