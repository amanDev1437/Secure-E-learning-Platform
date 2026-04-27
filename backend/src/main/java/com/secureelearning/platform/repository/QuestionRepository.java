package com.secureelearning.platform.repository;

import com.secureelearning.platform.entity.Exam;
import com.secureelearning.platform.entity.Question;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByExam(Exam exam);
}
