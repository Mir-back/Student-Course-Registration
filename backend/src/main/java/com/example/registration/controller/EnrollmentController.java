package com.example.registration.controller;

import com.example.registration.domain.EnrollmentStatus;
import com.example.registration.dto.EnrollmentRequest;
import com.example.registration.dto.EnrollmentResponse;
import com.example.registration.dto.ReviewEnrollmentRequest;
import com.example.registration.service.EnrollmentService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    public ResponseEntity<EnrollmentResponse> register(@Valid @RequestBody EnrollmentRequest request) {
        EnrollmentResponse response = enrollmentService.register(request);
        return ResponseEntity.created(URI.create("/api/enrollments/" + response.id())).body(response);
    }

    @GetMapping
    public List<EnrollmentResponse> list(@RequestParam(required = false) EnrollmentStatus status) {
        return enrollmentService.list(status);
    }

    @PatchMapping("/{id}/approve")
    public EnrollmentResponse approve(
            @PathVariable Long id,
            @Valid @RequestBody ReviewEnrollmentRequest request
    ) {
        return enrollmentService.approve(id, request);
    }

    @PatchMapping("/{id}/reject")
    public EnrollmentResponse reject(
            @PathVariable Long id,
            @Valid @RequestBody ReviewEnrollmentRequest request
    ) {
        return enrollmentService.reject(id, request);
    }
}
