package com.aschmid.vocabtrainer.config;

import org.keycloak.admin.client.Keycloak;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;

import static org.mockito.Mockito.mock;

/**
 * Test-Konfiguration, die den Keycloak Bean mockt. Dies verhindert, dass Tests versuchen, eine echte
 * Keycloak-Verbindung aufzubauen.
 */
@TestConfiguration
public class KeycloakTestConfig {

  @Bean
  @Primary
  public Keycloak keycloak() {
    return mock(Keycloak.class);
  }
}

