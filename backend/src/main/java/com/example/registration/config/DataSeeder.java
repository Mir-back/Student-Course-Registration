package com.example.registration.config;

import com.example.registration.domain.Course;
import com.example.registration.repository.CourseRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedCourses(CourseRepository courseRepository) {
        return args -> {
            if (courseRepository.count() > 0) {
                return;
            }
            courseRepository.save(course("CS101", "Introduction to Programming", "Core Java and problem solving foundations.", "Computer Science", "Dr. Aigerim S.", 4, 30, true, 4.7, 82));
            courseRepository.save(course("CS220", "Database Systems", "Relational modelling, SQL, indexing, and transactions.", "Computer Science", "Prof. Daniyar K.", 3, 24, true, 4.5, 64));
            courseRepository.save(course("BUS140", "Business Analytics", "Decision dashboards, metrics, and data storytelling.", "Business", "Ms. Laura Chen", 3, 28, true, 4.3, 51));
            courseRepository.save(course("MATH210", "Discrete Mathematics", "Logic, proofs, combinatorics, and graph theory.", "Mathematics", "Dr. Timur I.", 4, 22, true, 4.6, 47));
            courseRepository.save(course("ENG115", "Academic Writing", "Research writing, argument structure, and peer review.", "Humanities", "Dr. Sara Miller", 2, 20, false, 4.2, 35));
        };
    }

    private Course course(
            String code,
            String title,
            String description,
            String category,
            String instructor,
            Integer credits,
            Integer capacity,
            Boolean available,
            Double rating,
            Integer reviews
    ) {
        Course course = new Course();
        course.setCode(code);
        course.setTitle(title);
        course.setDescription(description);
        course.setCategory(category);
        course.setInstructor(instructor);
        course.setCredits(credits);
        course.setCapacity(capacity);
        course.setAvailable(available);
        course.setAverageRating(rating);
        course.setReviewCount(reviews);
        return course;
    }
}
