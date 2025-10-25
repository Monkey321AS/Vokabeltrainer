package com.aschmid.vocabtrainer.config;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;

public class ApplicationAuditAware implements AuditorAware<String> {
  @Override
  public Optional<String> getCurrentAuditor() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication == null || !authentication.isAuthenticated() || authentication instanceof AnonymousAuthenticationToken) {
      return Optional.empty();
    }

    // Extract user ID (subject) from Keycloak JWT
    Object principal = authentication.getPrincipal();
    if (principal instanceof Jwt) {
      Jwt jwt = (Jwt) principal;
      return Optional.ofNullable(jwt.getSubject());
    }

    return Optional.empty();
  }
}
