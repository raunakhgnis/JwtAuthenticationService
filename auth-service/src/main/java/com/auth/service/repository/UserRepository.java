package com.auth.service.repository;

import com.auth.service.model.User;
import jakarta.annotation.PostConstruct;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * In-memory user repository with hardcoded users for demo purposes.
 * In production, this would connect to a database.
 */
@Repository
public class UserRepository {

    private final Map<String, User> users = new HashMap<>();
    private final PasswordEncoder passwordEncoder;

    public UserRepository(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @PostConstruct
    public void init() {
        // Initialize sample users with encoded passwords
        users.put("admin@app.com", new User(
            "user-001",
            "admin@app.com",
            passwordEncoder.encode("admin123"),
            "ADMIN",
            "Admin User"
        ));

        users.put("student@app.com", new User(
            "user-002",
            "student@app.com",
            passwordEncoder.encode("student123"),
            "STUDENT",
            "John Student"
        ));

        users.put("faculty@app.com", new User(
            "user-003",
            "faculty@app.com",
            passwordEncoder.encode("faculty123"),
            "FACULTY",
            "Dr. Jane Faculty"
        ));

        System.out.println("=== Sample Users Initialized ===");
        System.out.println("admin@app.com / admin123 → ADMIN");
        System.out.println("student@app.com / student123 → STUDENT");
        System.out.println("faculty@app.com / faculty123 → FACULTY");
    }

    public Optional<User> findByEmail(String email) {
        return Optional.ofNullable(users.get(email.toLowerCase()));
    }

    public boolean validatePassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }
}
