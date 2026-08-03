package com.secureelearning.platform.repository;

import com.secureelearning.platform.entity.Course;
import com.secureelearning.platform.entity.Enrollment;
import com.secureelearning.platform.entity.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudentAndCourse(User student, Course course);

    Optional<Enrollment> findByStudentAndCourse(User student, Course course);

    long countByCourse(Course course);

    long countByStudent(User student);

    @EntityGraph(attributePaths = {"course", "course.instructor"})
    List<Enrollment> findByStudentOrderByCreatedAtDesc(User student);
}
