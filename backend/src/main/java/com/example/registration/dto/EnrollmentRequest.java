package com.example.registration.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record EnrollmentRequest(
        @Valid @NotNull StudentRequest student,
        @NotNull Long courseId,
        @Size(max = 800) String note
) {
}
