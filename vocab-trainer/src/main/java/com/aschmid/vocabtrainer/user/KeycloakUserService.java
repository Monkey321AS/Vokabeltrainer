package com.aschmid.vocabtrainer.user;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class KeycloakUserService {

  private final Keycloak keycloak;

  @Value("${keycloak.realm}")
  private String realm;

  public String getUserIdByEmail(String email) {
    try {
      List<UserRepresentation> users = keycloak.realm(realm)
          .users()
          .searchByEmail(email, true);

      if (users.isEmpty()) {
        throw new EntityNotFoundException("User not found with email: " + email);
      }

      if (users.size() > 1) {
        log.warn("Multiple users found with email: {}. Using first one.", email);
      }

      return users.get(0).getId();
    } catch (Exception e) {
      log.error("Error fetching user by email: {}", email, e);
      throw new RuntimeException("Error fetching user from Keycloak", e);
    }
  }
}

