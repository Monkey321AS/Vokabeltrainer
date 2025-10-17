package com.aschmid.vocabtrainer.deck;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service to "touch" a deck and trigger version increment and lastModifiedDate update. This is used when deck content
 * changes indirectly (e.g., when a new word is added).
 */
@Service
@RequiredArgsConstructor
public class DeckTouchService {

  @PersistenceContext
  private EntityManager entityManager;

  /**
   * Touch a deck to force version increment and lastModifiedDate update. This uses OPTIMISTIC_FORCE_INCREMENT to
   * trigger the update without changing any field.
   *
   * @param deck
   *     The deck to touch (must have an ID and be persistent)
   */
  @Transactional
  public void touch(Deck deck) {
    if (deck == null || deck.getId() == null) {
      throw new IllegalArgumentException("Deck must not be null and must have an ID");
    }

    // Get managed entity or reference
    Deck managed = entityManager.contains(deck) ? deck : entityManager.getReference(Deck.class, deck.getId());

    // Force version increment - this triggers @LastModifiedDate update via JPA Auditing
    entityManager.lock(managed, LockModeType.OPTIMISTIC_FORCE_INCREMENT);
  }
}

