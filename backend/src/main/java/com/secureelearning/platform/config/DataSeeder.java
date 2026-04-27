package com.secureelearning.platform.config;

import com.secureelearning.platform.entity.Role;
import com.secureelearning.platform.entity.User;
import com.secureelearning.platform.enums.RoleName;
import com.secureelearning.platform.repository.RoleRepository;
import com.secureelearning.platform.repository.UserRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(RoleRepository roleRepository, UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        for (RoleName roleName : RoleName.values()) {
            roleRepository.findByName(roleName).orElseGet(() -> {
                Role role = new Role();
                role.setName(roleName);
                return roleRepository.save(role);
            });
        }

        if (userRepository.findByUsername("admin").isEmpty()) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setFullName("Platform Admin");
            admin.setEmail("admin@securelearn.local");
            admin.setEmailHash(hash("admin@securelearn.local"));
            admin.setPassword(passwordEncoder.encode("Admin@123"));
            admin.setRoles(Set.of(roleRepository.findByName(RoleName.ROLE_ADMIN).orElseThrow()));
            userRepository.save(admin);
        }
    }

    private String hash(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception ex) {
            throw new IllegalStateException("Unable to hash value", ex);
        }
    }
}
