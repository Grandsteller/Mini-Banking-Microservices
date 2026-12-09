package com.example.account_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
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
}