package com.secureelearning.platform.repository;

import com.secureelearning.platform.entity.Course;
import com.secureelearning.platform.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {

    @Override
    @EntityGraph(attributePaths = "instructor")
    List<Course> findAll();

    @Override
    @EntityGraph(attributePaths = "instructor")
    Optional<Course> findById(Long id);

    @EntityGraph(attributePaths = "instructor")
    List<Course> findByInstructor(User instructor);

    long countByPublishedTrue();
}
