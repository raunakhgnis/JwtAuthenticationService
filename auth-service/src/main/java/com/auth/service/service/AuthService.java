package com.auth.service.service;

import com.auth.service.config.JwtTokenProvider;
import com.auth.service.dto.LoginRequest;
import com.auth.service.dto.LoginResponse;
import com.auth.service.model.User;
import com.auth.service.repository.UserRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(UserRepository userRepository, JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    public LoginResponse authenticate(LoginRequest request) {
        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RuntimeException("Invalid email or password"));

        // Validate password
        if (!userRepository.validatePassword(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }

        // Generate JWT token
        String token = jwtTokenProvider.generateToken(
                user.getId(),
                user.getEmail(),
                user.getRole()
        );

        return LoginResponse.builder()
                .token(token)
                .type("Bearer")
                .userId(user.getId())
                .email(user.getEmail())
                .role(user.getRole())
                .name(user.getName())
                .expiresIn(jwtTokenProvider.getExpirationMs())
                .build();
    }

    public String getPublicKey() {
        return jwtTokenProvider.getPublicKeyPem();
    }
}
