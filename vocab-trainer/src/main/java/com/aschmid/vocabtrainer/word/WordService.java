package com.aschmid.vocabtrainer.word;

import com.aschmid.vocabtrainer.chapter.Chapter;
import com.aschmid.vocabtrainer.chapter.ChapterRepository;
import com.aschmid.vocabtrainer.chapter.word.ChapterWord;
import com.aschmid.vocabtrainer.chapter.word.ChapterWordRepository;
import com.aschmid.vocabtrainer.common.PageResponse;
import com.aschmid.vocabtrainer.deck.Deck;
import com.aschmid.vocabtrainer.deck.DeckRepository;
import com.aschmid.vocabtrainer.deck.DeckTouchService;
import com.aschmid.vocabtrainer.deck.userpermission.DeckUserPermissionRepository;
import com.aschmid.vocabtrainer.security.PermissionService;
import com.aschmid.vocabtrainer.word.dto.WordMapper;
import com.aschmid.vocabtrainer.word.dto.WordRequestDto;
import com.aschmid.vocabtrainer.word.dto.WordResponseDto;
import com.aschmid.vocabtrainer.word.dto.WordUpdateRequestDto;
import com.aschmid.vocabtrainer.word.form.WordForm;
import com.aschmid.vocabtrainer.word.form.WordFormRepository;
import com.aschmid.vocabtrainer.word.form.dto.WordFormMapper;
import com.aschmid.vocabtrainer.word.form.dto.WordFormRequestDto;
import com.aschmid.vocabtrainer.word.progress.WordProgress;
import com.aschmid.vocabtrainer.word.progress.WordProgressRepository;
import com.aschmid.vocabtrainer.word.progress.WordProgressSyncService;
import com.aschmid.vocabtrainer.word.progress.dto.WordProgressMapper;
import com.aschmid.vocabtrainer.word.progress.dto.WordProgressRequestDto;
import com.aschmid.vocabtrainer.word.translation.WordTranslation;
import com.aschmid.vocabtrainer.word.translation.WordTranslationRepository;
import com.aschmid.vocabtrainer.word.translation.dto.WordTranslationMapper;
import com.aschmid.vocabtrainer.word.translation.dto.WordTranslationRequestDto;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WordService {

  private final WordRepository wordRepository;
  private final WordMapper wordMapper;
  private final WordFormRepository wordFormRepository;
  private final WordFormMapper wordFormMapper;
  private final WordTranslationRepository wordTranslationRepository;
  private final WordTranslationMapper wordTranslationMapper;
  private final WordProgressRepository wordProgressRepository;
  private final WordProgressMapper wordProgressMapper;
  private final ChapterRepository chapterRepository;
  private final ChapterWordRepository chapterWordRepository;
  private final DeckRepository deckRepository;
  private final DeckUserPermissionRepository deckUserPermissionRepository;
  private final DeckTouchService deckTouchService;
  private final WordProgressSyncService wordProgressSyncService;
  private final PermissionService permissionService;

  @Transactional
  public Long save(WordRequestDto request, Authentication connectedUser) {
    // Check permission to create words in this deck
    if (!permissionService.canEditDeck(request.deckId(), connectedUser)) {
      throw new SecurityException("You do not have permission to create words in this deck");
    }

    String userId = ((Jwt) connectedUser.getPrincipal()).getSubject();

    // Create and save the word
    Word word = wordMapper.toWord(request);
    word = wordRepository.save(word);

    // Create translations for each entry in the list
    for (String translationText : request.translations()) {
      WordTranslation translation = WordTranslation.builder()
          .translation(translationText)
          .context(request.context())
          .word(word)
          .build();
      wordTranslationRepository.save(translation);
    }

    // Associate with chapter if provided
    if (request.chapterId() != null) {
      Chapter chapter = chapterRepository.findById(request.chapterId())
          .orElseThrow(() -> new IllegalArgumentException("Chapter not found with id: " + request.chapterId()));
      ChapterWord chapterWord = ChapterWord.builder()
          .chapter(chapter)
          .word(word)
          .build();
      chapterWordRepository.save(chapterWord);
    }

    // Create initial WordProgress for the user who created the word
    WordProgress wordProgress = WordProgress.builder()
        .word(word)
        .userId(userId)
        .build();
    wordProgressRepository.save(wordProgress);

    // Touch the deck to trigger lastModifiedDate update for sync detection
    Deck deck = word.getDeck();
    deckTouchService.touch(deck);

    return word.getId();
  }

  public Long saveForm(WordFormRequestDto request) {
    WordForm wordForm = wordFormMapper.toWordForm(request);
    return wordFormRepository.save(wordForm).getId();
  }

  public Long saveTranslation(WordTranslationRequestDto request) {
    WordTranslation wordTranslation = wordTranslationMapper.toWordTranslation(request);
    return wordTranslationRepository.save(wordTranslation).getId();
  }

  public Long saveProgress(WordProgressRequestDto request) {
    WordProgress wordProgress = wordProgressMapper.toWordProgress(request);
    return wordProgressRepository.save(wordProgress).getId();
  }

  public WordResponseDto getById(Long id, Authentication authentication) {
    Word word = wordRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Word not found with id: " + id));

    // Check permission to view the deck
    if (!permissionService.canViewDeck(word.getDeck().getId(), authentication)) {
      throw new SecurityException("You do not have permission to view this word");
    }

    return wordMapper.toWordResponse(word);
  }

  public PageResponse<WordResponseDto> findAllWordsByDeck(int page, int size, Long deckId,
      Authentication authentication) {
    // Check permission to view the deck
    if (!permissionService.canViewDeck(deckId, authentication)) {
      throw new SecurityException("You do not have permission to view words in this deck");
    }

    Pageable pageable = PageRequest.of(page, size, Sort.by("createdDate").descending());
    Page<Word> wordsPage = wordRepository.findByDeckId(pageable, deckId);
    List<WordResponseDto> wordResponseDto = wordsPage.stream().map(wordMapper::toWordResponse).toList();
    return new PageResponse<>(wordResponseDto, wordsPage.getNumber(), wordsPage.getSize(),
        wordsPage.getTotalElements(), wordsPage.getTotalPages(), wordsPage.isFirst(),
        wordsPage.isLast());
  }

  /**
   * Ensures that WordProgress entries exist for all words in a deck for a specific user. This is called lazily when a
   * user accesses a deck to learn. Only creates missing entries to save database operations.
   */
  @Transactional
  public void ensureWordProgressForDeck(Long deckId, String userId) {
    List<Word> allWordsInDeck = wordRepository.findByDeckIdOrderByCreatedDateDesc(deckId);

    for (Word word : allWordsInDeck) {
      // Check if WordProgress already exists
      if (wordProgressRepository.findByWordIdAndUserId(word.getId(), userId).isEmpty()) {
        // Create new WordProgress entry
        WordProgress wordProgress = WordProgress.builder()
            .word(word)
            .userId(userId)
            .build();
        wordProgressRepository.save(wordProgress);
      }
    }
  }

  /**
   * Smart synchronization: Only creates WordProgress entries if the deck was updated since the user's last access.
   * Updates the lastAccessedDate timestamp. This is the most efficient method for regular learning sessions.
   *
   * @param deckId
   *     The ID of the deck
   * @param userId
   *     The ID of the user
   * @return true if new WordProgress entries were created, false if no sync was needed
   */
  @Transactional
  public boolean syncWordProgressIfNeeded(Long deckId, String userId) {
    // Get the deck to check its last modified date
    Deck deck = deckRepository.findById(deckId)
        .orElseThrow(() -> new EntityNotFoundException("Deck not found with id: " + deckId));

    // Get the user's permission entry for this deck
    var permission = deckUserPermissionRepository.findByDeckIdAndUserId(deckId, userId);

    boolean syncNeeded = false;

    if (permission.isPresent()) {
      var userPermission = permission.get();
      var lastAccessed = userPermission.getLastAccessedDate();
      var deckLastModified = deck.getLastModifiedDate();

      // Check if deck was modified since last access (or if user never accessed it)
      if (lastAccessed == null || (deckLastModified != null && deckLastModified.isAfter(lastAccessed))) {
        // Deck was updated, sync needed
        wordProgressSyncService.ensureWordProgressForDeckBatch(deckId, userId);
        syncNeeded = true;
      }

      // Update the last accessed timestamp
      userPermission.setLastAccessedDate(java.time.LocalDateTime.now());
      deckUserPermissionRepository.save(userPermission);
    } else {
      // User doesn't have explicit permission entry (might be the owner)
      // Always sync in this case
      wordProgressSyncService.ensureWordProgressForDeckBatch(deckId, userId);
      syncNeeded = true;
    }

    return syncNeeded;
  }

  public List<WordResponseDto> findUnassignedWordsByDeck(Long deckId, Authentication authentication) {
    // Check permission to view the deck
    if (!permissionService.canViewDeck(deckId, authentication)) {
      throw new SecurityException("You do not have permission to view words in this deck");
    }

    List<Word> unassignedWords = wordRepository.findUnassignedWordsByDeckId(deckId);
    return unassignedWords.stream()
        .map(wordMapper::toWordResponse)
        .toList();
  }

  @Transactional
  public void update(Long wordId, WordUpdateRequestDto request, Authentication connectedUser) {
    // Check permission
    if (!permissionService.canEditWord(wordId, connectedUser)) {
      throw new SecurityException("You do not have permission to edit this word");
    }

    // Find the word
    Word word = wordRepository.findById(wordId)
        .orElseThrow(() -> new EntityNotFoundException("Word not found with id: " + wordId));

    // Update word fields
    word.setBaseForm(request.baseForm());
    word.setScriptForm(request.scriptForm());
    word.setTransliteration(request.transliteration());
    if (request.partOfSpeech() != null && !request.partOfSpeech().isBlank()) {
      word.setPartOfSpeech(com.aschmid.vocabtrainer.common.PartOfSpeech.valueOf(request.partOfSpeech()));
    } else {
      word.setPartOfSpeech(null);
    }
    word.setNotes(request.notes());

    wordRepository.save(word);

    // Delete existing translations
    List<WordTranslation> existingTranslations = wordTranslationRepository.findByWordId(wordId);
    wordTranslationRepository.deleteAll(existingTranslations);

    // Create new translations
    for (String translationText : request.translations()) {
      WordTranslation translation = WordTranslation.builder()
          .translation(translationText)
          .context(request.context())
          .word(word)
          .build();
      wordTranslationRepository.save(translation);
    }

    // Touch the deck to trigger version increment and lastModifiedDate update
    deckTouchService.touch(word.getDeck());
  }

  @Transactional
  public void delete(Long id, Authentication authentication) {
    // Check permission to delete (must be able to edit the word)
    if (!permissionService.canEditWord(id, authentication)) {
      throw new SecurityException("You do not have permission to delete this word");
    }

    Word word = wordRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Word not found with id: " + id));

    // Delete all related entities
    // 1. Delete all translations
    wordTranslationRepository.deleteByWordId(id);

    // 2. Delete all forms
    wordFormRepository.deleteByWordId(id);

    // 3. Delete all progress entries
    wordProgressRepository.deleteByWordId(id);

    // 4. Delete all chapter-word relations
    chapterWordRepository.deleteByWordId(id);

    // 5. Delete the word itself
    wordRepository.delete(word);

    // Touch the deck to trigger version increment and lastModifiedDate update
    deckTouchService.touch(word.getDeck());
  }
}
