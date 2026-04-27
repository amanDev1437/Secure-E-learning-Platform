package com.secureelearning.platform.repository;

import com.secureelearning.platform.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmailHash(String emailHash);
    long countByRoles_Name(com.secureelearning.platform.enums.RoleName name);
}
