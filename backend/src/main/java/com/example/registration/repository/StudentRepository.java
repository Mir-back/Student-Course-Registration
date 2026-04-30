package com.example.registration.repository;

import com.example.registration.domain.Student;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmailIgnoreCase(String email);

    Optional<Student> findByStudentNumberIgnoreCase(String studentNumber);
}
