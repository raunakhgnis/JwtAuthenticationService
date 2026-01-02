package com.auth.gateway.config;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicReference;

@Component
public class JwtValidator {

    @Value("${auth.service.public-key-url:http://localhost:8081/auth/public-key}")
    private String publicKeyUrl;

    private final AtomicReference<PublicKey> publicKeyRef = new AtomicReference<>();
    private final WebClient webClient = WebClient.create();

    @PostConstruct
    public void init() {
        refreshPublicKey();
    }

    public void refreshPublicKey() {
        try {
            webClient.get()
                    .uri(publicKeyUrl)
                    .retrieve()
                    .bodyToMono(java.util.Map.class)
                    .subscribe(response -> {
                        try {
                            String pemKey = (String) response.get("publicKey");
                            PublicKey publicKey = parsePublicKey(pemKey);
                            publicKeyRef.set(publicKey);
                            System.out.println("JWT Public Key loaded successfully");
                        } catch (Exception e) {
                            System.err.println("Failed to parse public key: " + e.getMessage());
                        }
                    }, error -> {
                        System.err.println("Failed to fetch public key: " + error.getMessage());
                    });
        } catch (Exception e) {
            System.err.println("Error fetching public key: " + e.getMessage());
        }
    }

    private PublicKey parsePublicKey(String pemKey) throws Exception {
        String publicKeyPEM = pemKey
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");

        byte[] decoded = Base64.getDecoder().decode(publicKeyPEM);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decoded);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return keyFactory.generatePublic(keySpec);
    }

    public Claims validateToken(String token) {
        PublicKey publicKey = publicKeyRef.get();
        if (publicKey == null) {
            throw new RuntimeException("Public key not available");
        }

        return Jwts.parser()
                .verifyWith(publicKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractRole(String token) {
        Claims claims = validateToken(token);
        return claims.get("role", String.class);
    }

    public boolean isTokenValid(String token) {
        try {
            validateToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
