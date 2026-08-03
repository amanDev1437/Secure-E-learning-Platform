package com.secureelearning.platform.repository;

import com.secureelearning.platform.entity.ExamAnswer;
import com.secureelearning.platform.entity.ExamResult;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExamAnswerRepository extends JpaRepository<ExamAnswer, Long> {

    @EntityGraph(attributePaths = "question")
    List<ExamAnswer> findByResult(ExamResult result);
}
