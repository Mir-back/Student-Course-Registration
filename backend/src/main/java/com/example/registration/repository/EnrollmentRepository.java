package com.example.registration.repository;

import com.example.registration.domain.Enrollment;
import com.example.registration.domain.EnrollmentStatus;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    List<Enrollment> findAllByOrderByRequestedAtDesc();

    List<Enrollment> findByStatusOrderByRequestedAtDesc(EnrollmentStatus status);

    boolean existsByStudent_EmailIgnoreCaseAndCourse_IdAndStatusIn(
            String email,
            Long courseId,
            Collection<EnrollmentStatus> statuses
    );

    boolean existsByStudent_StudentNumberIgnoreCaseAndCourse_IdAndStatusIn(
            String studentNumber,
            Long courseId,
            Collection<EnrollmentStatus> statuses
    );

    long countByCourse_IdAndStatus(Long courseId, EnrollmentStatus status);
}
