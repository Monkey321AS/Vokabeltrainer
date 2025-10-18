package com.aschmid.vocabtrainer.word.progress;

import com.aschmid.vocabtrainer.user.User;
import com.aschmid.vocabtrainer.word.Word;
import com.aschmid.vocabtrainer.word.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service responsible for synchronizing WordProgress entries for users. Separated to allow proper transaction
 * management when called from other services.
 */
@Service
@RequiredArgsConstructor
public class WordProgressSyncService {

  private final WordRepository wordRepository;
  private final WordProgressRepository wordProgressRepository;

  /**
   * Ensures that WordProgress entries exist for all words in a deck for a specific user. This is called lazily when a
   * user accesses a deck to learn. Only creates missing entries to save database operations.
   */
  @Transactional
  public void ensureWordProgressForDeck(Long deckId, Long userId) {
    List<Word> allWordsInDeck = wordRepository.findByDeckIdOrderByCreatedDateDesc(deckId);

    for (Word word : allWordsInDeck) {
      // Check if WordProgress already exists
      if (wordProgressRepository.findByWordIdAndUserId(word.getId(), userId).isEmpty()) {
        // Create new WordProgress entry
        WordProgress wordProgress = WordProgress.builder()
            .word(word)
            .user(User.builder().id(userId).build()) // Use proxy to avoid loading full user
            .build();
        wordProgressRepository.save(wordProgress);
      }
    }
  }

  /**
   * Batch version for better performance with large decks. Creates all missing WordProgress entries in one go.
   */
  @Transactional
  public void ensureWordProgressForDeckBatch(Long deckId, Long userId) {
    List<Word> allWordsInDeck = wordRepository.findByDeckIdOrderByCreatedDateDesc(deckId);

    // Get all existing WordProgress entries for this user and deck
    List<WordProgress> existingProgress = wordProgressRepository.findByUserId(userId);
    List<Long> existingWordIds = existingProgress.stream()
        .map(wp -> wp.getWord().getId())
        .toList();

    // Filter out words that already have progress
    List<WordProgress> newProgressEntries = allWordsInDeck.stream()
        .filter(word -> !existingWordIds.contains(word.getId()))
        .map(word -> WordProgress.builder()
            .word(word)
            .user(User.builder().id(userId).build())
            .build())
        .collect(java.util.stream.Collectors.toList());

    // Batch save all new entries
    if (!newProgressEntries.isEmpty()) {
      wordProgressRepository.saveAll(newProgressEntries);
    }
  }
}
