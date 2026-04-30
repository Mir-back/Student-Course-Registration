package com.example.registration.service;

import com.example.registration.domain.Course;
import com.example.registration.domain.EnrollmentStatus;
import com.example.registration.dto.CourseRequest;
import com.example.registration.dto.CourseResponse;
import com.example.registration.exception.BadRequestException;
import com.example.registration.exception.ResourceNotFoundException;
import com.example.registration.repository.CourseRepository;
import com.example.registration.repository.EnrollmentRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public CourseService(CourseRepository courseRepository, EnrollmentRepository enrollmentRepository) {
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> search(String search, String category, Boolean available) {
        String cleanedSearch = clean(search);
        String cleanedCategory = clean(category);
        return courseRepository.search(cleanedSearch, cleanedCategory, available)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CourseResponse get(Long id) {
        return toResponse(findCourse(id));
    }

    @Transactional
    public CourseResponse create(CourseRequest request) {
        courseRepository.findByCodeIgnoreCase(request.code()).ifPresent(course -> {
            throw new BadRequestException("Course code already exists");
        });
        Course course = new Course();
        apply(request, course);
        return toResponse(courseRepository.save(course));
    }

    @Transactional
    public CourseResponse update(Long id, CourseRequest request) {
        Course course = findCourse(id);
        courseRepository.findByCodeIgnoreCase(request.code())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new BadRequestException("Course code already exists");
                });
        apply(request, course);
        return toResponse(course);
    }

    @Transactional
    public void delete(Long id) {
        Course course = findCourse(id);
        long approved = enrollmentRepository.countByCourse_IdAndStatus(id, EnrollmentStatus.APPROVED);
        if (approved > 0) {
            throw new BadRequestException("Cannot delete a course with approved enrollments");
        }
        courseRepository.delete(course);
    }

    Course findCourse(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found"));
    }

    CourseResponse toResponse(Course course) {
        long approved = enrollmentRepository.countByCourse_IdAndStatus(course.getId(), EnrollmentStatus.APPROVED);
        int seatsLeft = Math.max(0, course.getCapacity() - (int) approved);
        return new CourseResponse(
                course.getId(),
                course.getCode(),
                course.getTitle(),
                course.getDescription(),
                course.getCategory(),
                course.getInstructor(),
                course.getCredits(),
                course.getCapacity(),
                course.getAvailable(),
                course.getAverageRating(),
                course.getReviewCount(),
                approved,
                seatsLeft
        );
    }

    private void apply(CourseRequest request, Course course) {
        course.setCode(request.code().trim().toUpperCase());
        course.setTitle(request.title().trim());
        course.setDescription(request.description().trim());
        course.setCategory(request.category().trim());
        course.setInstructor(request.instructor().trim());
        course.setCredits(request.credits());
        course.setCapacity(request.capacity());
        course.setAvailable(request.available() == null || request.available());
        course.setAverageRating(request.averageRating());
        course.setReviewCount(request.reviewCount() == null ? 0 : request.reviewCount());
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}
