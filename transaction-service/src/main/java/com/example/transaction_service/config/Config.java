package com.example.transaction_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

import feign.RequestInterceptor;

@Configuration
public class Config {
	@Bean
	SecurityFilterChain api(HttpSecurity http) throws Exception {
	    return http
	        .authorizeHttpRequests(a -> a
	            .requestMatchers("/actuator/health/**").permitAll()
	            .anyRequest().authenticated())
	        .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()))
	        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
	        .csrf(c -> c.disable())
	        .build();
	}
	
	@Bean
	RequestInterceptor bearerTokenRelay() {
	    return template -> {
	        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
	        if (auth instanceof JwtAuthenticationToken jwtAuth) {
	            template.header(HttpHeaders.AUTHORIZATION,
	                    "Bearer " + jwtAuth.getToken().getTokenValue());
	        }
	    };
	}
}
