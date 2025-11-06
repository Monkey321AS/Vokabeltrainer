package com.aschmid.vocabtrainer.security;

import com.aschmid.vocabtrainer.chapter.Chapter;
import com.aschmid.vocabtrainer.chapter.ChapterRepository;
import com.aschmid.vocabtrainer.deck.Deck;
import com.aschmid.vocabtrainer.deck.DeckRepository;
import com.aschmid.vocabtrainer.deck.DeckRole;
import com.aschmid.vocabtrainer.deck.userpermission.DeckUserPermission;
import com.aschmid.vocabtrainer.deck.userpermission.DeckUserPermissionRepository;
import com.aschmid.vocabtrainer.word.Word;
import com.aschmid.vocabtrainer.word.WordRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Service for checking user permissions on decks, chapters, and words.
 */
@Service
@RequiredArgsConstructor
public class PermissionService {

  private final DeckRepository deckRepository;
  private final DeckUserPermissionRepository deckUserPermissionRepository;
  private final ChapterRepository chapterRepository;
  private final WordRepository wordRepository;

  /**
   * Checks if the authenticated user can view the specified deck. A user can view a deck if they are: - The owner
   * (creator) of the deck, OR - Have any role (VIEWER, EDITOR, OWNER) via DeckUserPermission, OR - The deck is shared
   * (isShared = true)
   *
   * @param deckId
   *     The ID of the deck
   * @param authentication
   *     The authentication object
   * @return true if the user can view, false otherwise
   */
  public boolean canViewDeck(Long deckId, Authentication authentication) {
    String userId = getUserId(authentication);
    if (userId == null) {
      return false;
    }

    Deck deck = deckRepository.findById(deckId)
        .orElseThrow(() -> new EntityNotFoundException("Deck not found with id: " + deckId));

    // Check if deck is shared
    if (Boolean.TRUE.equals(deck.getIsShared())) {
      return true;
    }

    // Check if user is the owner
    if (deck.getCreatedBy().equals(userId)) {
      return true;
    }

    // Check if user has any permission
    Optional<DeckUserPermission> permission = deckUserPermissionRepository.findByDeckIdAndUserId(deckId, userId);
    return permission.isPresent();
  }

  /**
   * Extracts the user ID from the authentication object.
   *
   * @param authentication
   *     The authentication object
   * @return The user ID (subject from JWT), or null if not available
   */
  private String getUserId(Authentication authentication) {
    if (authentication == null || authentication.getPrincipal() == null) {
      return null;
    }

    if (authentication.getPrincipal() instanceof Jwt jwt) {
      return jwt.getSubject();
    }

    return null;
  }

  /**
   * Checks if the authenticated user can edit the specified chapter. This checks the permission on the parent deck.
   *
   * @param chapterId
   *     The ID of the chapter
   * @param authentication
   *     The authentication object
   * @return true if the user can edit, false otherwise
   */
  public boolean canEditChapter(Long chapterId, Authentication authentication) {
    Chapter chapter = chapterRepository.findById(chapterId)
        .orElseThrow(() -> new EntityNotFoundException("Chapter not found with id: " + chapterId));

    return canEditDeck(chapter.getDeck().getId(), authentication);
  }

  /**
   * Checks if the authenticated user can edit the specified deck. A user can edit a deck if they are: - The owner
   * (creator) of the deck, OR - Have EDITOR or OWNER role via DeckUserPermission
   *
   * @param deckId
   *     The ID of the deck
   * @param authentication
   *     The authentication object
   * @return true if the user can edit, false otherwise
   */
  public boolean canEditDeck(Long deckId, Authentication authentication) {
    String userId = getUserId(authentication);
    if (userId == null) {
      return false;
    }

    Deck deck = deckRepository.findById(deckId)
        .orElseThrow(() -> new EntityNotFoundException("Deck not found with id: " + deckId));

    // Check if user is the owner (creator)
    if (deck.getCreatedBy().equals(userId)) {
      return true;
    }

    // Check if user has EDITOR or OWNER permission
    Optional<DeckUserPermission> permission = deckUserPermissionRepository.findByDeckIdAndUserId(deckId, userId);
    return permission.isPresent() &&
        (permission.get().getRole() == DeckRole.EDITOR || permission.get().getRole() == DeckRole.OWNER);
  }

  /**
   * Checks if the authenticated user can edit the specified word. This checks the permission on the parent deck.
   *
   * @param wordId
   *     The ID of the word
   * @param authentication
   *     The authentication object
   * @return true if the user can edit, false otherwise
   */
  public boolean canEditWord(Long wordId, Authentication authentication) {
    Word word = wordRepository.findById(wordId)
        .orElseThrow(() -> new EntityNotFoundException("Word not found with id: " + wordId));

    return canEditDeck(word.getDeck().getId(), authentication);
  }

  /**
   * Checks if the user is the owner of the deck.
   *
   * @param deckId
   *     The ID of the deck
   * @param authentication
   *     The authentication object
   * @return true if the user is the owner
   */
  public boolean isOwnerOfDeck(Long deckId, Authentication authentication) {
    String userId = getUserId(authentication);
    if (userId == null) {
      return false;
    }

    Deck deck = deckRepository.findById(deckId)
        .orElseThrow(() -> new EntityNotFoundException("Deck not found with id: " + deckId));

    return deck.getCreatedBy().equals(userId);
  }
}

