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
import java.util.Optional;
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

        String normalizedEmail = normalizeEmail(request.student().email());
        String normalizedStudentNumber = normalizeStudentNumber(request.student().studentNumber());

        boolean duplicate = enrollmentRepository.existsByStudent_EmailIgnoreCaseAndCourse_IdAndStatusIn(
                normalizedEmail,
                course.getId(),
                List.of(EnrollmentStatus.PENDING, EnrollmentStatus.APPROVED)
        ) || enrollmentRepository.existsByStudent_StudentNumberIgnoreCaseAndCourse_IdAndStatusIn(
                normalizedStudentNumber,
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
        String normalizedEmail = normalizeEmail(request.email());
        String normalizedStudentNumber = normalizeStudentNumber(request.studentNumber());

        Optional<Student> existingByEmail = studentRepository.findByEmailIgnoreCase(normalizedEmail);
        Optional<Student> existingByStudentNumber = studentRepository.findByStudentNumberIgnoreCase(normalizedStudentNumber);

        if (existingByEmail.isPresent() && existingByStudentNumber.isPresent()
                && !existingByEmail.get().getId().equals(existingByStudentNumber.get().getId())) {
            throw new BadRequestException("Student email and student number belong to different records");
        }

        Student student = existingByEmail.or(() -> existingByStudentNumber).orElseGet(Student::new);
        return saveOrUpdateStudent(student, request, normalizedEmail, normalizedStudentNumber);
    }

    private Student saveOrUpdateStudent(
            Student student,
            StudentRequest request,
            String normalizedEmail,
            String normalizedStudentNumber
    ) {
        student.setStudentNumber(normalizedStudentNumber);
        student.setFullName(request.fullName().trim());
        student.setEmail(normalizedEmail);
        student.setMajor(request.major().trim());
        student.setYearLevel(request.yearLevel());
        if (student.getId() == null) {
            return studentRepository.save(student);
        }
        return student;
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String normalizeStudentNumber(String studentNumber) {
        return studentNumber.trim().toUpperCase();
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
