package com.secureelearning.platform.repository;

import com.secureelearning.platform.entity.ExamAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamAnswerRepository extends JpaRepository<ExamAnswer, Long> {
}
