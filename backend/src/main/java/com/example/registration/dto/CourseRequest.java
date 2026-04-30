package com.example.registration.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CourseRequest(
        @NotBlank String code,
        @NotBlank String title,
        @NotBlank String description,
        @NotBlank String category,
        @NotBlank String instructor,
        @NotNull @Min(1) @Max(10) Integer credits,
        @NotNull @Min(1) Integer capacity,
        Boolean available,
        @Min(0) @Max(5) Double averageRating,
        @Min(0) Integer reviewCount
) {
}
