package com.aschmid.vocabtrainer.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
public class CorsConfig {

  @Value("${application.cors.allowed-origins:http://localhost:4200}")
  private String allowedOrigins;

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();

    // Erlaubte Origins (Frontend-URL) - verwende allowedOriginPatterns für allowCredentials
    configuration.setAllowedOriginPatterns(Arrays.asList(allowedOrigins.split(",")));

    // Erlaubte HTTP-Methoden
    configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));

    // Erlaubte Headers
    configuration.setAllowedHeaders(List.of("*"));

    // Erlaube Credentials (für Keycloak Token)
    configuration.setAllowCredentials(true);

    // Exponierte Headers
    configuration.setExposedHeaders(Arrays.asList("Authorization", "Content-Type"));

    // Max Age für Preflight-Requests
    configuration.setMaxAge(3600L);

    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    // Registriere für alle Pfade
    source.registerCorsConfiguration("/**", configuration);

    return source;
  }
}
