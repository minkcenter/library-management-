
package com.example.library.library.DTO.Request;

import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UserPatchRequest(

        @Size(max = 50, message = "Username must not exceed 50 characters")

        String username,

        @Size(max = 100, message = "Full name must not exceed 100 characters")
        @Pattern(
                regexp = "^[\\p{L}]+(?:\\s[\\p{L}]+)*$",
                message = "Full name can only contain letters and single spaces"
        )
        String fullName,

        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth
) {
}
