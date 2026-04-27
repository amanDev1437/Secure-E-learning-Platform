package com.secureelearning.platform.service;

import com.secureelearning.platform.dto.AuthRequest;
import com.secureelearning.platform.dto.AuthResponse;
import com.secureelearning.platform.dto.RegisterRequest;
import com.secureelearning.platform.entity.User;
import com.secureelearning.platform.enums.RoleName;
import com.secureelearning.platform.repository.RoleRepository;
import com.secureelearning.platform.repository.UserRepository;
import com.secureelearning.platform.security.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final ActivityLogService activityLogService;

    public AuthService(
        UserRepository userRepository,
        RoleRepository roleRepository,
        PasswordEncoder passwordEncoder,
        AuthenticationManager authenticationManager,
        JwtService jwtService,
        ActivityLogService activityLogService
    ) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.activityLogService = activityLogService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request, HttpServletRequest httpRequest) {
        String emailHash = hash(request.email().trim().toLowerCase());
        userRepository.findByUsername(request.username()).ifPresent(user -> {
            throw new IllegalArgumentException("Username already exists");
        });
        userRepository.findByEmailHash(emailHash).ifPresent(user -> {
            throw new IllegalArgumentException("Email already exists");
        });

        User user = new User();
        user.setUsername(request.username().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setEmailHash(emailHash);
        user.setFullName(request.fullName().trim());
        user.setPassword(passwordEncoder.encode(request.password()));
        Set<RoleName> requestedRoles = request.roles() == null || request.roles().isEmpty()
            ? Set.of(RoleName.ROLE_STUDENT)
            : request.roles().stream()
                .map(String::trim)
                .map(role -> role.startsWith("ROLE_") ? role : "ROLE_" + role)
                .map(String::toUpperCase)
                .map(RoleName::valueOf)
                .collect(Collectors.toSet());
        user.setRoles(requestedRoles.stream()
            .map(roleName -> roleRepository.findByName(roleName).orElseThrow())
            .collect(Collectors.toSet()));

        User savedUser = userRepository.save(user);
        activityLogService.log(savedUser, "REGISTER", "User registration completed", httpRequest.getRemoteAddr());
        return buildAuthResponse(savedUser);
    }

    public AuthResponse login(AuthRequest request, HttpServletRequest httpRequest) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );
        User user = userRepository.findByUsername(request.username()).orElseThrow();
        activityLogService.log(user, "LOGIN", "User logged in", httpRequest.getRemoteAddr());
        return buildAuthResponse(user);
    }

    public User getCurrentUser(String username) {
        return userRepository.findByUsername(username).orElseThrow();
    }

    private AuthResponse buildAuthResponse(User user) {
        Set<String> roles = user.getRoles().stream().map(role -> role.getName().name()).collect(Collectors.toSet());
        String token = jwtService.generateToken(
            new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(), java.util.List.of()),
            Map.of("roles", roles, "fullName", user.getFullName())
        );
        return new AuthResponse(token, user.getId(), user.getUsername(), user.getFullName(), roles);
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
