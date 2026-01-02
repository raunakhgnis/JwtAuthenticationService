package com.auth.service.config;

import io.jsonwebtoken.Jwts;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.security.*;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

@Component
public class JwtTokenProvider {

    @Value("${jwt.expiration:3600000}")
    private long jwtExpiration; // 1 hour default

    private KeyPair keyPair;

    @PostConstruct
    public void init() throws Exception {
        // Generate RSA key pair for JWT signing
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048);
        this.keyPair = keyPairGenerator.generateKeyPair();
        
        System.out.println("=== RSA Key Pair Generated for JWT Signing ===");
        System.out.println("Public Key (Base64): " + Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded()));
    }

    public String generateToken(String userId, String email, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + jwtExpiration);

        return Jwts.builder()
                .subject(userId)
                .claims(Map.of(
                    "email", email,
                    "role", role,
                    "scope", "ui api"
                ))
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(keyPair.getPrivate(), Jwts.SIG.RS256)
                .compact();
    }

    public PublicKey getPublicKey() {
        return keyPair.getPublic();
    }

    public String getPublicKeyPem() {
        String base64 = Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
        return "-----BEGIN PUBLIC KEY-----\n" + 
               formatBase64(base64) + 
               "\n-----END PUBLIC KEY-----";
    }

    private String formatBase64(String base64) {
        StringBuilder formatted = new StringBuilder();
        for (int i = 0; i < base64.length(); i += 64) {
            formatted.append(base64, i, Math.min(i + 64, base64.length()));
            if (i + 64 < base64.length()) {
                formatted.append("\n");
            }
        }
        return formatted.toString();
    }

    public long getExpirationMs() {
        return jwtExpiration;
    }
}
