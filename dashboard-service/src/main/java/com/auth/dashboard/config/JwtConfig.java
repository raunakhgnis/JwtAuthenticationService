package com.auth.dashboard.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.web.client.RestTemplate;

import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@Configuration
public class JwtConfig {

    @Value("${auth.service.public-key-url:http://localhost:8081/auth/public-key}")
    private String publicKeyUrl;

    private final AtomicReference<NimbusJwtDecoder> decoderRef = new AtomicReference<>();
    private final RestTemplate restTemplate = new RestTemplate();

    @Bean
    public JwtDecoder jwtDecoder() {
        // Return a custom JwtDecoder that fetches/refreshes the public key as needed
        return new JwtDecoder() {
            @Override
            public Jwt decode(String token) throws JwtException {
                NimbusJwtDecoder decoder = decoderRef.get();
                
                if (decoder == null) {
                    decoder = createDecoder();
                    decoderRef.set(decoder);
                }
                
                try {
                    return decoder.decode(token);
                } catch (JwtException e) {
                    // If decoding fails, try refreshing the public key (in case auth-service restarted)
                    System.out.println("JWT decode failed, attempting to refresh public key...");
                    decoder = createDecoder();
                    decoderRef.set(decoder);
                    return decoder.decode(token);
                }
            }
        };
    }

    private NimbusJwtDecoder createDecoder() {
        try {
            @SuppressWarnings("unchecked")
            Map<String, String> response = restTemplate.getForObject(publicKeyUrl, Map.class);
            
            if (response == null || !response.containsKey("publicKey")) {
                throw new RuntimeException("Failed to fetch public key from auth service");
            }
            
            String pemKey = response.get("publicKey");
            RSAPublicKey publicKey = parsePublicKey(pemKey);
            
            System.out.println("Successfully fetched and parsed JWT public key from auth service");
            return NimbusJwtDecoder.withPublicKey(publicKey).build();
        } catch (Exception e) {
            throw new RuntimeException("Failed to configure JWT decoder: " + e.getMessage(), e);
        }
    }

    private RSAPublicKey parsePublicKey(String pemKey) throws Exception {
        String publicKeyPEM = pemKey
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");

        byte[] decoded = Base64.getDecoder().decode(publicKeyPEM);
        X509EncodedKeySpec keySpec = new X509EncodedKeySpec(decoded);
        KeyFactory keyFactory = KeyFactory.getInstance("RSA");
        return (RSAPublicKey) keyFactory.generatePublic(keySpec);
    }
}
