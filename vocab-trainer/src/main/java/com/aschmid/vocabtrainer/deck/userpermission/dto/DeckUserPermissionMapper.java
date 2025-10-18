package com.aschmid.vocabtrainer.deck.userpermission.dto;

import com.aschmid.vocabtrainer.deck.Deck;
import com.aschmid.vocabtrainer.deck.DeckRepository;
import com.aschmid.vocabtrainer.deck.DeckRole;
import com.aschmid.vocabtrainer.deck.userpermission.DeckUserPermission;
import com.aschmid.vocabtrainer.user.User;
import com.aschmid.vocabtrainer.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DeckUserPermissionMapper {

  private final DeckRepository deckRepository;
  private final UserRepository userRepository;

  public DeckUserPermission toDeckUserPermission(DeckUserPermissionRequestDto request) {
    DeckUserPermission.DeckUserPermissionBuilder builder = DeckUserPermission.builder()
        .id(request.id())
        .role(parseDeckRole(request.role()));

    if (request.deckId() != null) {
      Deck deck = deckRepository.findById(request.deckId())
          .orElseThrow(() -> new IllegalArgumentException("Deck not found with id: " + request.deckId()));
      builder.deck(deck);
    }

    if (request.userId() != null) {
      User user = userRepository.findById(request.userId())
          .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + request.userId()));
      builder.user(user);
    }

    return builder.build();
  }

  private DeckRole parseDeckRole(String role) {
    if (role == null || role.trim().isEmpty()) {
      return DeckRole.VIEWER;
    }

    try {
      return DeckRole.valueOf(role.trim().toUpperCase());
    } catch (IllegalArgumentException e) {
      String normalized = role.trim().toLowerCase();
      return switch (normalized) {
        case "owner" -> DeckRole.OWNER;
        case "editor" -> DeckRole.EDITOR;
        case "viewer" -> DeckRole.VIEWER;
        default -> DeckRole.VIEWER;
      };
    }
  }
}
