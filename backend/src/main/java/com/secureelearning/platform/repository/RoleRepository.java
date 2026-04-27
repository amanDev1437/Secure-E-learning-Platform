package com.secureelearning.platform.repository;

import com.secureelearning.platform.entity.Role;
import com.secureelearning.platform.enums.RoleName;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(RoleName name);
}
