package com.example.registration.dto;

import jakarta.validation.constraints.Size;

public record ReviewEnrollmentRequest(
        @Size(max = 800) String managerComment
) {
}
