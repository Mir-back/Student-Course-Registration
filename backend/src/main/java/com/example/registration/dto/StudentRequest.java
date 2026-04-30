package com.example.registration.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record StudentRequest(
        @NotBlank String studentNumber,
        @NotBlank String fullName,
        @Email @NotBlank String email,
        @NotBlank String major,
        @Min(1) @Max(6) Integer yearLevel
) {
}
