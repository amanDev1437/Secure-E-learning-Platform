package com.secureelearning.platform.repository;

import com.secureelearning.platform.entity.Course;
import com.secureelearning.platform.entity.Exam;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByCourse(Course course);
}
