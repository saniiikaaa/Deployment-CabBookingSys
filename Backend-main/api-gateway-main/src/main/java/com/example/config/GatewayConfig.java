package com.example.config;

import com.example.filter.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Autowired
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // ============ PUBLIC ROUTES (No JWT Required) ============
                
                // User Service - Public endpoints
                .route("user-register", r -> r
                        .path("/users/register")
                        .uri("http://localhost:8082"))
                
                .route("user-login", r -> r
                        .path("/users/login")
                        .uri("http://localhost:8082"))
                
                // Health check endpoints - Public
                .route("fare-health", r -> r
                        .path("/fare/health")
                        .uri("http://localhost:8085"))
                
                .route("payment-health", r -> r
                        .path("/payments/health")
                        .uri("http://localhost:8086"))
                
                .route("routes-health", r -> r
                        .path("/routes/health")
                        .filters(f -> f
                                .rewritePath("/routes/health", "/api/v1/routes/health"))
                        .uri("http://localhost:8098"))
                
                // ============ PROTECTED ROUTES (JWT Required) ============
                
                // User Service - Protected endpoints
                .route("user-service-protected", r -> r
                        .path("/users/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationFilter))
                        .uri("http://localhost:8082"))
                
                // Ride Service - All endpoints protected
                .route("ride-service", r -> r
                        .path("/rides/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationFilter))
                        .uri("http://localhost:8083"))
                
                // Cab Service - All endpoints protected
                .route("cab-service", r -> r
                        .path("/cab/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationFilter))
                        .uri("http://localhost:8084"))
                
                // Fare Service - Protected endpoints
                .route("fare-service", r -> r
                        .path("/fare/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationFilter))
                        .uri("http://localhost:8085"))
                
                // Payment Service - Protected endpoints
                .route("payment-service", r -> r
                        .path("/payments/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationFilter))
                        .uri("http://localhost:8086"))
                
                // Notification Service - Protected endpoints
                .route("notification-service", r -> r
                        .path("/notifications/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationFilter))
                        .uri("http://localhost:8087"))
                
                // Routing Service - Protected endpoints (catch-all for other routes)
                .route("routing-service", r -> r
                        .path("/routes/**")
                        .filters(f -> f
                                .filter(jwtAuthenticationFilter)
                                .rewritePath("/routes/(?<segment>.*)", "/api/v1/routes/${segment}"))
                        .uri("http://localhost:8098"))
                
                .build();
    }
}
