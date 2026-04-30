package com.example.registration.repository;

import com.example.registration.domain.Course;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CourseRepository extends JpaRepository<Course, Long> {

    Optional<Course> findByCodeIgnoreCase(String code);

    @Query("""
            select c from Course c
            where (:search is null
                or lower(c.code) like lower(concat('%', :search, '%'))
                or lower(c.title) like lower(concat('%', :search, '%'))
                or lower(c.instructor) like lower(concat('%', :search, '%')))
              and (:category is null or lower(c.category) = lower(:category))
              and (:available is null or c.available = :available)
            order by c.code
            """)
    List<Course> search(
            @Param("search") String search,
            @Param("category") String category,
            @Param("available") Boolean available
    );
}
