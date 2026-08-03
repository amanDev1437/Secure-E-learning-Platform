package com.secureelearning.platform.repository;

import com.secureelearning.platform.entity.ActivityLog;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityLogRepository extends JpaRepository<ActivityLog, Long> {

    @EntityGraph(attributePaths = "user")
    List<ActivityLog> findTop20ByOrderByCreatedAtDesc();

    @EntityGraph(attributePaths = "user")
    List<ActivityLog> findAllByOrderByCreatedAtDesc();
}
