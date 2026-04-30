package com.example.registration.dto;

public record CourseResponse(
        Long id,
        String code,
        String title,
        String description,
        String category,
        String instructor,
        Integer credits,
        Integer capacity,
        Boolean available,
        Double averageRating,
        Integer reviewCount,
        Long approvedEnrollments,
        Integer seatsLeft
) {
}
