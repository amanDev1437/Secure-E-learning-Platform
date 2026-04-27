package com.secureelearning.platform.repository;

import com.secureelearning.platform.entity.Exam;
import com.secureelearning.platform.entity.ExamResult;
import com.secureelearning.platform.entity.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamResultRepository extends JpaRepository<ExamResult, Long> {
    List<ExamResult> findByStudent(User student);
    List<ExamResult> findByExam(Exam exam);
    long countByStudent(User student);
}
