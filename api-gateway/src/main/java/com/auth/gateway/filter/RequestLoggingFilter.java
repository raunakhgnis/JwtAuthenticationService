package com.auth.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Instant;

@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        String requestPath = exchange.getRequest().getPath().value();
        String method = exchange.getRequest().getMethod().name();
        String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
        String role = exchange.getRequest().getHeaders().getFirst("X-User-Role");
        
        long startTime = Instant.now().toEpochMilli();
        
        System.out.printf("[GATEWAY] %s %s | User: %s | Role: %s%n", 
                method, requestPath, userId != null ? userId : "anonymous", role != null ? role : "none");
        
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            long duration = Instant.now().toEpochMilli() - startTime;
            int statusCode = exchange.getResponse().getStatusCode() != null 
                    ? exchange.getResponse().getStatusCode().value() 
                    : 0;
            System.out.printf("[GATEWAY] Response: %d | Duration: %dms%n", statusCode, duration);
        }));
    }

    @Override
    public int getOrder() {
        return -200; // Before JWT filter
    }
}
