package com.aschmid.vocabtrainer.deck;

import com.aschmid.vocabtrainer.common.PageResponse;
import com.aschmid.vocabtrainer.deck.dto.DeckMapper;
import com.aschmid.vocabtrainer.deck.dto.DeckRequestDto;
import com.aschmid.vocabtrainer.deck.dto.DeckResponseDto;
import com.aschmid.vocabtrainer.deck.userpermission.DeckUserPermission;
import com.aschmid.vocabtrainer.deck.userpermission.DeckUserPermissionRepository;
import com.aschmid.vocabtrainer.deck.userpermission.dto.DeckUserPermissionMapper;
import com.aschmid.vocabtrainer.deck.userpermission.dto.DeckUserPermissionRequestDto;
import com.aschmid.vocabtrainer.deck.userpermission.dto.DeckUserPermissionUpdateRequestDto;
import com.aschmid.vocabtrainer.security.PermissionService;
import com.aschmid.vocabtrainer.user.KeycloakUserService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class DeckService {

  private final DeckRepository deckRepository;
  private final DeckMapper deckMapper;
  private final DeckUserPermissionRepository deckUserPermissionRepository;
  private final DeckUserPermissionMapper deckUserPermissionMapper;
  private final PermissionService permissionService;
  private final KeycloakUserService keycloakUserService;

  public Long save(DeckRequestDto request) {
    Deck deck = deckMapper.toDeck(request);
    return deckRepository.save(deck).getId();
  }

  public DeckResponseDto getById(Long id) {
    Deck deck = deckRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Deck not found with id: " + id));
    return deckMapper.toDeckResponse(deck);
  }

  public PageResponse<DeckResponseDto> findAllDecks(int page, int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
    Page<Deck> decks = deckRepository.findAll(pageable);
    List<DeckResponseDto> deckResponsDtos = decks.stream()
        .map(deckMapper::toDeckResponse)
        .toList();
    return new PageResponse<>(
        deckResponsDtos,
        decks.getNumber(),
        decks.getSize(),
        decks.getTotalElements(),
        decks.getTotalPages(),
        decks.isFirst(),
        decks.isLast()
    );
  }

  public List<DeckResponseDto> findDecksByUser(String userId) {
    List<Deck> decks = deckRepository.findByCreatedByOrderByCreatedDateDesc(userId);
    return decks.stream()
        .map(deckMapper::toDeckResponse)
        .toList();
  }

  public List<DeckResponseDto> findSharedDecks() {
    List<Deck> decks = deckRepository.findByIsSharedTrueOrderByCreatedDateDesc();
    return decks.stream()
        .map(deckMapper::toDeckResponse)
        .toList();
  }

  public List<DeckResponseDto> findDecksWithUserPermission(String userId) {
    List<Deck> decks = deckRepository.findDecksWithUserPermission(userId);
    return decks.stream()
        .map(deckMapper::toDeckResponse)
        .toList();
  }

  public Long addUserPermission(DeckUserPermissionRequestDto request) {
    DeckUserPermission deckUserPermission = deckUserPermissionMapper.toDeckUserPermission(request);
    Deck deck = deckUserPermission.getDeck();
    if (deck != null && !deck.getIsShared()) {
      deck.setIsShared(true);
      deckRepository.save(deck);
    }
    return deckUserPermissionRepository.save(deckUserPermission).getId();
  }

  @Transactional
  public void updateUserPermission(DeckUserPermissionUpdateRequestDto request, Authentication authentication) {
    // Only the owner can update permissions
    if (!permissionService.isOwnerOfDeck(request.deckId(), authentication)) {
      throw new SecurityException("Only the deck owner can update user permissions");
    }

    // Get userId from email via Keycloak
    String userId = keycloakUserService.getUserIdByEmail(request.email());

    // Verify deck exists
    Deck deck = deckRepository.findById(request.deckId())
        .orElseThrow(() -> new EntityNotFoundException("Deck not found with id: " + request.deckId()));

    // Find existing permission
    Optional<DeckUserPermission> existingPermission =
        deckUserPermissionRepository.findByDeckIdAndUserId(request.deckId(), userId);

    DeckRole role;
    try {
      role = DeckRole.valueOf(request.role().toUpperCase());
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException(
          "Invalid role: " + request.role() + ". Valid roles are: VIEWER, EDITOR, OWNER");
    }

    if (existingPermission.isPresent()) {
      // Update existing permission
      DeckUserPermission permission = existingPermission.get();
      permission.setRole(role);
      deckUserPermissionRepository.save(permission);
    } else {
      // Create new permission
      DeckUserPermission newPermission = DeckUserPermission.builder()
          .deck(deck)
          .userId(userId)
          .role(role)
          .build();
      deckUserPermissionRepository.save(newPermission);

      // Set deck as shared if not already
      if (!deck.getIsShared()) {
        deck.setIsShared(true);
        deckRepository.save(deck);
      }
    }
  }
}
