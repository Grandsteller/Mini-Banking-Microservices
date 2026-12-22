package com.example.Gateway;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {

        return builder.routes()

            .route("customer", r -> r
                .path("/api/customers/**")
                .uri("lb://customer-service"))

            .route("account", r -> r
                .path("/api/accounts/**")
                .uri("lb://account-service"))

            .route("transaction", r -> r
                .path("/api/transactions/**")
                .uri("lb://transaction-service"))

            .route("statement", r -> r
                .path("/api/statements/**")
                .uri("lb://statement-service"))

            .build();
    }
    
    @Bean
    SecurityWebFilterChain gatewaySecurity(ServerHttpSecurity http) {
        return http
            .authorizeExchange(e -> e
                .pathMatchers("/api/public/**").permitAll()
                .anyExchange().authenticated())
            .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()))
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .build();
    }
}
