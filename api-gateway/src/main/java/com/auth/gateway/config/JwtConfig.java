package com.auth.gateway.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.NimbusReactiveJwtDecoder;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.security.KeyFactory;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Map;

@Configuration
public class JwtConfig {

    @Value("${auth.service.public-key-url:http://localhost:8081/auth/public-key}")
    private String publicKeyUrl;

    @Bean
    public ReactiveJwtDecoder jwtDecoder() {
        // Create a decoder that fetches the public key from Auth Service
        WebClient webClient = WebClient.create();
        
        return token -> {
            return webClient.get()
                    .uri(publicKeyUrl)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .flatMap(response -> {
                        try {
                            String pemKey = (String) response.get("publicKey");
                            RSAPublicKey publicKey = parsePublicKey(pemKey);
                            NimbusReactiveJwtDecoder decoder = NimbusReactiveJwtDecoder.withPublicKey(publicKey).build();
                            return decoder.decode(token);
                        } catch (Exception e) {
                            return Mono.error(new RuntimeException("Failed to decode JWT: " + e.getMessage()));
                        }
                    });
        };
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
