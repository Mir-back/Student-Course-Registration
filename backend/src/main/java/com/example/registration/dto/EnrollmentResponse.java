package com.example.registration.dto;

import com.example.registration.domain.EnrollmentStatus;
import java.time.LocalDateTime;

public record EnrollmentResponse(
        Long id,
        EnrollmentStatus status,
        Long studentId,
        String studentNumber,
        String studentName,
        String studentEmail,
        Long courseId,
        String courseCode,
        String courseTitle,
        String note,
        String managerComment,
        LocalDateTime requestedAt,
        LocalDateTime reviewedAt
) {
}
