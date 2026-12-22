package com.example.transaction_service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.http.HttpHeaders;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProvider;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;

import feign.RequestInterceptor;
import java.util.HashMap;
import java.util.Map;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
@Configuration
@EnableScheduling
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

	@Bean
	AuthorizedClientServiceOAuth2AuthorizedClientManager authorizedClientManager(
	        ClientRegistrationRepository clients,
	        OAuth2AuthorizedClientService clientService) {
	    OAuth2AuthorizedClientProvider provider =
	        OAuth2AuthorizedClientProviderBuilder.builder()
	            .clientCredentials()
	            .build();
	    AuthorizedClientServiceOAuth2AuthorizedClientManager manager =
	        new AuthorizedClientServiceOAuth2AuthorizedClientManager(clients, clientService);
	    manager.setAuthorizedClientProvider(provider);
	    return manager;
	}

	@Bean
	RequestInterceptor serviceTokenInterceptor(
	        AuthorizedClientServiceOAuth2AuthorizedClientManager clientManager) {
	    return template -> {
	        var authorizeRequest = OAuth2AuthorizeRequest
	            .withClientRegistrationId("transaction-service")
	            .principal("transaction-service")
	            .build();
	        var authorizedClient = clientManager.authorize(authorizeRequest);
	        if (authorizedClient != null) {
	            template.header(HttpHeaders.AUTHORIZATION,
	                "Bearer " + authorizedClient.getAccessToken().getTokenValue());
	        }
	    };
	}
	  @Bean
	  public ProducerFactory<String, String> producerFactory(
	          @Value("${spring.kafka.bootstrap-servers}") String bootstrapServers) {
	      Map<String, Object> config = new HashMap<>();
	      config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
	      config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
	      config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
	      config.put(ProducerConfig.ACKS_CONFIG, "all");
	      return new DefaultKafkaProducerFactory<>(config);
	  }

	  @Bean
	  public KafkaTemplate<String, String> kafkaTemplate(ProducerFactory<String, String> producerFactory) {
	      return new KafkaTemplate<>(producerFactory);
	  }

}
