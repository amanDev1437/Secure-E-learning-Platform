package com.secureelearning.platform.repository;

import com.secureelearning.platform.entity.Course;
import com.secureelearning.platform.entity.CourseMaterial;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseMaterialRepository extends JpaRepository<CourseMaterial, Long> {
    List<CourseMaterial> findByCourse(Course course);
}
