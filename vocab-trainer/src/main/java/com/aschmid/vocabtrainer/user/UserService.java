package com.aschmid.vocabtrainer.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service to resolve user IDs to usernames. This service extracts usernames from JWT tokens in the security context.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {

  /**
   * Get username for a specific user ID. Note: This can only resolve the current user's username from the token. For
   * other users, we would need to query Keycloak Admin API with service account.
   */
  public String getUsernameById(String userId) {
    String currentUserId = getCurrentUserId();

    if (userId != null && userId.equals(currentUserId)) {
      return getCurrentUsername();
    }

    // For other users, we return null or could implement Keycloak Admin API call here
    // with a service account that has proper permissions
    return null;
  }

  /**
   * Get the current user's ID from the security context
   */
  public String getCurrentUserId() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
      return jwt.getSubject();
    }
    return null;
  }

  /**
   * Get the current user's username from the security context
   */
  public String getCurrentUsername() {
    Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
    if (authentication != null && authentication.getPrincipal() instanceof Jwt jwt) {
      return jwt.getClaimAsString("preferred_username");
    }
    return null;
  }

  /**
   * Get usernames for multiple user IDs. For now, this only resolves the current user.
   */
  public Map<String, String> getUsernamesByIds(List<String> userIds) {
    Map<String, String> result = new HashMap<>();
    String currentUserId = getCurrentUserId();
    String currentUsername = getCurrentUsername();

    if (currentUserId != null && currentUsername != null) {
      for (String userId : userIds) {
        if (userId.equals(currentUserId)) {
          result.put(userId, currentUsername);
        }
      }
    }

    return result;
  }
}

