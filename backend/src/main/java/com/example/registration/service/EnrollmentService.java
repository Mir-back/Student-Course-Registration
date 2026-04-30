package com.example.registration.service;

import com.example.registration.domain.Course;
import com.example.registration.domain.Enrollment;
import com.example.registration.domain.EnrollmentStatus;
import com.example.registration.domain.Student;
import com.example.registration.dto.EnrollmentRequest;
import com.example.registration.dto.EnrollmentResponse;
import com.example.registration.dto.ReviewEnrollmentRequest;
import com.example.registration.dto.StudentRequest;
import com.example.registration.exception.BadRequestException;
import com.example.registration.exception.ResourceNotFoundException;
import com.example.registration.repository.EnrollmentRepository;
import com.example.registration.repository.StudentRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EnrollmentService {

    private final CourseService courseService;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;

    public EnrollmentService(
            CourseService courseService,
            StudentRepository studentRepository,
            EnrollmentRepository enrollmentRepository
    ) {
        this.courseService = courseService;
        this.studentRepository = studentRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional
    public EnrollmentResponse register(EnrollmentRequest request) {
        Course course = courseService.findCourse(request.courseId());
        if (!Boolean.TRUE.equals(course.getAvailable())) {
            throw new BadRequestException("Course is not available for registration");
        }

        boolean duplicate = enrollmentRepository.existsByStudent_EmailIgnoreCaseAndCourse_IdAndStatusIn(
                request.student().email(),
                course.getId(),
                List.of(EnrollmentStatus.PENDING, EnrollmentStatus.APPROVED)
        );
        if (duplicate) {
            throw new BadRequestException("Student already has an active enrollment for this course");
        }

        Student student = findOrCreateStudent(request.student());
        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setNote(request.note());
        enrollment.setStatus(EnrollmentStatus.PENDING);
        return toResponse(enrollmentRepository.save(enrollment));
    }

    @Transactional(readOnly = true)
    public List<EnrollmentResponse> list(EnrollmentStatus status) {
        List<Enrollment> enrollments = status == null
                ? enrollmentRepository.findAllByOrderByRequestedAtDesc()
                : enrollmentRepository.findByStatusOrderByRequestedAtDesc(status);
        return enrollments.stream().map(this::toResponse).toList();
    }

    @Transactional
    public EnrollmentResponse approve(Long id, ReviewEnrollmentRequest request) {
        Enrollment enrollment = findEnrollment(id);
        ensurePending(enrollment);
        long approved = enrollmentRepository.countByCourse_IdAndStatus(
                enrollment.getCourse().getId(),
                EnrollmentStatus.APPROVED
        );
        if (approved >= enrollment.getCourse().getCapacity()) {
            throw new BadRequestException("Course capacity has been reached");
        }
        enrollment.setStatus(EnrollmentStatus.APPROVED);
        enrollment.setManagerComment(request.managerComment());
        enrollment.setReviewedAt(LocalDateTime.now());
        return toResponse(enrollment);
    }

    @Transactional
    public EnrollmentResponse reject(Long id, ReviewEnrollmentRequest request) {
        Enrollment enrollment = findEnrollment(id);
        ensurePending(enrollment);
        enrollment.setStatus(EnrollmentStatus.REJECTED);
        enrollment.setManagerComment(request.managerComment());
        enrollment.setReviewedAt(LocalDateTime.now());
        return toResponse(enrollment);
    }

    private Student findOrCreateStudent(StudentRequest request) {
        return studentRepository.findByEmailIgnoreCase(request.email())
                .map(existing -> updateStudent(existing, request))
                .orElseGet(() -> createStudent(request));
    }

    private Student createStudent(StudentRequest request) {
        Student student = new Student();
        student.setStudentNumber(request.studentNumber().trim());
        student.setFullName(request.fullName().trim());
        student.setEmail(request.email().trim().toLowerCase());
        student.setMajor(request.major().trim());
        student.setYearLevel(request.yearLevel());
        return studentRepository.save(student);
    }

    private Student updateStudent(Student student, StudentRequest request) {
        student.setStudentNumber(request.studentNumber().trim());
        student.setFullName(request.fullName().trim());
        student.setMajor(request.major().trim());
        student.setYearLevel(request.yearLevel());
        return student;
    }

    private Enrollment findEnrollment(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
    }

    private void ensurePending(Enrollment enrollment) {
        if (enrollment.getStatus() != EnrollmentStatus.PENDING) {
            throw new BadRequestException("Only pending enrollments can be reviewed");
        }
    }

    private EnrollmentResponse toResponse(Enrollment enrollment) {
        return new EnrollmentResponse(
                enrollment.getId(),
                enrollment.getStatus(),
                enrollment.getStudent().getId(),
                enrollment.getStudent().getStudentNumber(),
                enrollment.getStudent().getFullName(),
                enrollment.getStudent().getEmail(),
                enrollment.getCourse().getId(),
                enrollment.getCourse().getCode(),
                enrollment.getCourse().getTitle(),
                enrollment.getNote(),
                enrollment.getManagerComment(),
                enrollment.getRequestedAt(),
                enrollment.getReviewedAt()
        );
    }
}
