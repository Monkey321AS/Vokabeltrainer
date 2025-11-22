package com.aschmid.vocabtrainer.deck;

import com.aschmid.vocabtrainer.chapter.Chapter;
import com.aschmid.vocabtrainer.chapter.ChapterRepository;
import com.aschmid.vocabtrainer.chapter.word.ChapterWordRepository;
import com.aschmid.vocabtrainer.common.LanguageCode;
import com.aschmid.vocabtrainer.common.PageResponse;
import com.aschmid.vocabtrainer.deck.dto.DeckMapper;
import com.aschmid.vocabtrainer.deck.dto.DeckRequestDto;
import com.aschmid.vocabtrainer.deck.dto.DeckResponseDto;
import com.aschmid.vocabtrainer.deck.dto.DeckUpdateRequestDto;
import com.aschmid.vocabtrainer.deck.userpermission.DeckUserPermission;
import com.aschmid.vocabtrainer.deck.userpermission.DeckUserPermissionRepository;
import com.aschmid.vocabtrainer.deck.userpermission.dto.DeckUserPermissionMapper;
import com.aschmid.vocabtrainer.deck.userpermission.dto.DeckUserPermissionRequestDto;
import com.aschmid.vocabtrainer.deck.userpermission.dto.DeckUserPermissionUpdateRequestDto;
import com.aschmid.vocabtrainer.security.PermissionService;
import com.aschmid.vocabtrainer.user.KeycloakUserService;
import com.aschmid.vocabtrainer.word.Word;
import com.aschmid.vocabtrainer.word.WordRepository;
import com.aschmid.vocabtrainer.word.form.WordFormRepository;
import com.aschmid.vocabtrainer.word.progress.WordProgressRepository;
import com.aschmid.vocabtrainer.word.translation.WordTranslationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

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
  private final WordRepository wordRepository;
  private final ChapterRepository chapterRepository;
  private final ChapterWordRepository chapterWordRepository;
  private final WordTranslationRepository wordTranslationRepository;
  private final WordFormRepository wordFormRepository;
  private final WordProgressRepository wordProgressRepository;

  public Long save(DeckRequestDto request) {
    Deck deck = deckMapper.toDeck(request);
    return deckRepository.save(deck).getId();
  }

  @Transactional
  public void update(Long id, DeckUpdateRequestDto request, Authentication authentication) {
    // Check if user has permission to update (owner or editor)
    if (!permissionService.canEditDeck(id, authentication)) {
      throw new SecurityException("You do not have permission to update this deck");
    }

    Deck deck = deckRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Deck not found with id: " + id));

    // Update deck properties
    deck.setTitle(request.title());
    deck.setDescription(request.description());

    // Convert String to LanguageCode
    try {
      LanguageCode languageCode = LanguageCode.valueOf(request.language().toUpperCase());
      deck.setLanguage(languageCode);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException("Invalid language code: " + request.language());
    }

    if (request.isShared() != null) {
      deck.setIsShared(request.isShared());
    }

    deckRepository.save(deck);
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

  public PageResponse<DeckResponseDto> findSharedDecks(int page, int size, String titleFilter) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
    Page<Deck> deckPage;
    if (titleFilter != null && !titleFilter.isBlank()) {
      deckPage = deckRepository.findByIsSharedTrueAndTitleContainingIgnoreCase(titleFilter.trim(), pageable);
    } else {
      deckPage = deckRepository.findByIsSharedTrue(pageable);
    }
    List<DeckResponseDto> deckResponsDtos = deckPage.stream()
        .map(deckMapper::toDeckResponse)
        .toList();
    return new PageResponse<>(
        deckResponsDtos,
        deckPage.getNumber(),
        deckPage.getSize(),
        deckPage.getTotalElements(),
        deckPage.getTotalPages(),
        deckPage.isFirst(),
        deckPage.isLast()
    );
  }

  public List<DeckResponseDto> findSharedDecks(String titleFilter) {
    if (titleFilter != null && !titleFilter.isBlank()) {
      return deckRepository.findByIsSharedTrueAndTitleContainingIgnoreCaseOrderByCreatedDateDesc(titleFilter.trim())
          .stream()
          .map(deckMapper::toDeckResponse)
          .toList();
    }
    return findSharedDecks();
  }

  public List<DeckResponseDto> findSharedDecks() {
    return deckRepository.findByIsSharedTrueOrderByCreatedDateDesc().stream()
        .map(deckMapper::toDeckResponse)
        .toList();
  }

  public List<DeckResponseDto> findDecksWithUserPermission(String userId) {
    List<Deck> decks = deckRepository.findDecksWithUserPermission(userId);
    return decks.stream()
        .map(deckMapper::toDeckResponse)
        .toList();
  }

  /**
   * Get the permission of the current user for a specific deck. Returns the role (OWNER, EDITOR, VIEWER) or null if no
   * permission.
   */
  public DeckRole getUserPermissionForDeck(Long deckId, Authentication authentication) {
    String userId = ((org.springframework.security.oauth2.jwt.Jwt) authentication.getPrincipal()).getSubject();

    // Check if deck exists
    Deck deck = deckRepository.findById(deckId)
        .orElseThrow(() -> new EntityNotFoundException("Deck not found with id: " + deckId));

    // Check if user has explicit permission first (this takes precedence)
    Optional<DeckUserPermission> permission =
        deckUserPermissionRepository.findByDeckIdAndUserId(deckId, userId);

    if (permission.isPresent()) {
      return permission.get().getRole();
    }

    // If no explicit permission, check if user is the owner (creator)
    if (deck.getCreatedBy().equals(userId)) {
      return DeckRole.OWNER;
    }

    return null;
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

  public void addSharedDeckToCurrentUser(Long deckId, Authentication authentication) {
    String userId = ((org.springframework.security.oauth2.jwt.Jwt) authentication.getPrincipal()).getSubject();
    Deck deck = deckRepository.findById(deckId)
        .orElseThrow(() -> new EntityNotFoundException("Deck not found with id: " + deckId));
    if (!Boolean.TRUE.equals(deck.getIsShared())) {
      throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Deck is not shared");
    }
    if (permissionService.isOwnerOfDeck(deckId, authentication)) {
      return;
    }
    boolean alreadyHasPermission = deckUserPermissionRepository.findByDeckIdAndUserId(deckId, userId).isPresent();
    if (alreadyHasPermission) {
      return;
    }
    DeckUserPermission permission = DeckUserPermission.builder()
        .deck(deck)
        .userId(userId)
        .role(DeckRole.VIEWER)
        .build();
    deckUserPermissionRepository.save(permission);
  }

  @Transactional
  public void delete(Long id, Authentication authentication) {
    // Check if user has permission to delete (owner or editor)
    if (!permissionService.canEditDeck(id, authentication)) {
      throw new SecurityException("You do not have permission to delete this deck");
    }

    Deck deck = deckRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Deck not found with id: " + id));

    // Delete all related entities in correct order
    // 1. First, get all words and chapters of this deck
    List<Word> words = wordRepository.findByDeckIdOrderByCreatedDateDesc(id);
    List<Chapter> chapters = chapterRepository.findByDeckIdOrderByOrderIndexAsc(id);

    // 2. Delete all word-related data (translations, forms, progress, chapter-word relations)
    for (Word word : words) {
      wordTranslationRepository.deleteByWordId(word.getId());
      wordFormRepository.deleteByWordId(word.getId());
      wordProgressRepository.deleteByWordId(word.getId());
      chapterWordRepository.deleteByWordId(word.getId());
    }

    // 3. Delete all words
    wordRepository.deleteAll(words);

    // 4. Delete all chapter-word relations for these chapters (if any remain)
    for (Chapter chapter : chapters) {
      chapterWordRepository.deleteByChapterId(chapter.getId());
    }

    // 5. Delete all chapters
    chapterRepository.deleteAll(chapters);

    // 6. Delete all deck user permissions
    List<DeckUserPermission> permissions = deckUserPermissionRepository.findByDeckId(id);
    deckUserPermissionRepository.deleteAll(permissions);

    // 7. Finally, delete the deck itself
    deckRepository.delete(deck);
  }
}
