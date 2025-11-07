package com.aschmid.vocabtrainer.chapter;

import com.aschmid.vocabtrainer.chapter.dto.ChapterMapper;
import com.aschmid.vocabtrainer.chapter.dto.ChapterRequestDto;
import com.aschmid.vocabtrainer.chapter.dto.ChapterResponseDto;
import com.aschmid.vocabtrainer.chapter.dto.ChapterUpdateRequestDto;
import com.aschmid.vocabtrainer.chapter.word.ChapterWord;
import com.aschmid.vocabtrainer.chapter.word.ChapterWordRepository;
import com.aschmid.vocabtrainer.chapter.word.dto.ChapterWordMapper;
import com.aschmid.vocabtrainer.chapter.word.dto.ChapterWordRequestDto;
import com.aschmid.vocabtrainer.common.PageResponse;
import com.aschmid.vocabtrainer.deck.DeckTouchService;
import com.aschmid.vocabtrainer.security.PermissionService;
import com.aschmid.vocabtrainer.word.Word;
import com.aschmid.vocabtrainer.word.WordRepository;
import com.aschmid.vocabtrainer.word.dto.WordMapper;
import com.aschmid.vocabtrainer.word.dto.WordResponseDto;
import com.aschmid.vocabtrainer.word.form.WordFormRepository;
import com.aschmid.vocabtrainer.word.progress.WordProgressRepository;
import com.aschmid.vocabtrainer.word.translation.WordTranslationRepository;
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

@Service
@RequiredArgsConstructor
public class ChapterService {

  private final ChapterRepository chapterRepository;
  private final ChapterMapper chapterMapper;
  private final ChapterWordRepository chapterWordRepository;
  private final ChapterWordMapper chapterWordMapper;
  private final WordMapper wordMapper;
  private final DeckTouchService deckTouchService;
  private final PermissionService permissionService;
  private final WordRepository wordRepository;
  private final WordTranslationRepository wordTranslationRepository;
  private final WordFormRepository wordFormRepository;
  private final WordProgressRepository wordProgressRepository;

  public Long save(ChapterRequestDto request, Authentication authentication) {
    // Check permission to create chapters in this deck
    if (!permissionService.canEditDeck(request.deckId(), authentication)) {
      throw new SecurityException("You do not have permission to create chapters in this deck");
    }

    // Validate that title is unique within the deck
    if (chapterRepository.existsByDeckIdAndTitle(request.deckId(), request.title())) {
      throw new IllegalArgumentException("A chapter with title '" + request.title() + "' already exists in this deck");
    }

    // Validate that orderIndex is unique within the deck
    if (chapterRepository.existsByDeckIdAndOrderIndex(request.deckId(), request.orderIndex())) {
      throw new IllegalArgumentException(
          "A chapter with order index " + request.orderIndex() + " already exists in this deck");
    }

    Chapter chapter = chapterMapper.toChapter(request);

    return chapterRepository.save(chapter).getId();
  }

  public ChapterResponseDto getById(Long id, Authentication authentication) {
    Chapter chapter = chapterRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Chapter not found with id: " + id));

    // Check permission to view the deck
    if (!permissionService.canViewDeck(chapter.getDeck().getId(), authentication)) {
      throw new SecurityException("You do not have permission to view this chapter");
    }

    return chapterMapper.toChapterResponse(chapter);
  }

  public PageResponse<ChapterResponseDto> findAllChapters(int page, int size) {
    Pageable pageable = PageRequest.of(page, size, Sort.by("orderIndex").ascending());
    Page<Chapter> chapters = chapterRepository.findAll(pageable);
    List<ChapterResponseDto> chapterResponsDtos = chapters.stream()
        .map(chapterMapper::toChapterResponse)
        .toList();
    return new PageResponse<>(
        chapterResponsDtos,
        chapters.getNumber(),
        chapters.getSize(),
        chapters.getTotalElements(),
        chapters.getTotalPages(),
        chapters.isFirst(),
        chapters.isLast()
    );
  }

  public List<ChapterResponseDto> findChaptersByDeck(Long deckId, Authentication authentication) {
    // Check permission to view the deck
    if (!permissionService.canViewDeck(deckId, authentication)) {
      throw new SecurityException("You do not have permission to view chapters in this deck");
    }

    List<Chapter> chapters = chapterRepository.findByDeckIdOrderByOrderIndexAsc(deckId);
    return chapters.stream()
        .map(chapterMapper::toChapterResponse)
        .toList();
  }

  @Transactional
  public Long addWord(ChapterWordRequestDto request, Authentication authentication) {
    // Check permission to edit the chapter (which checks the deck permission)
    if (!permissionService.canEditChapter(request.chapterId(), authentication)) {
      throw new SecurityException("You do not have permission to add words to this chapter");
    }

    ChapterWord chapterWord = chapterWordMapper.toChapterWord(request);
    ChapterWord saved = chapterWordRepository.save(chapterWord);

    // Touch the deck to trigger lastModifiedDate update for sync detection
    // We need to load the chapter with its deck to avoid lazy loading issues
    Chapter chapter = chapterRepository.findByIdWithDeck(request.chapterId())
        .orElseThrow(() -> new EntityNotFoundException("Chapter not found with id: " + request.chapterId()));

    deckTouchService.touch(chapter.getDeck());

    return saved.getId();
  }

  @Transactional
  public void removeWord(Long chapterId, Long wordId, Authentication authentication) {
    // Check permission to edit the chapter
    if (!permissionService.canEditChapter(chapterId, authentication)) {
      throw new SecurityException("You do not have permission to remove words from this chapter");
    }

    // Verify chapter exists
    Chapter chapter = chapterRepository.findById(chapterId)
        .orElseThrow(() -> new EntityNotFoundException("Chapter not found with id: " + chapterId));

    // Verify word exists
    if (!wordRepository.existsById(wordId)) {
      throw new EntityNotFoundException("Word not found with id: " + wordId);
    }

    // Remove the word from the chapter
    chapterWordRepository.deleteByChapterIdAndWordId(chapterId, wordId);

    // Touch the deck to trigger lastModifiedDate update
    deckTouchService.touch(chapter.getDeck());
  }

  public List<WordResponseDto> getWordsByChapter(Long chapterId, Authentication authentication) {
    // Verify chapter exists
    Chapter chapter = chapterRepository.findById(chapterId)
        .orElseThrow(() -> new EntityNotFoundException("Chapter not found with id: " + chapterId));

    // Check permission to view the deck
    if (!permissionService.canViewDeck(chapter.getDeck().getId(), authentication)) {
      throw new SecurityException("You do not have permission to view words in this chapter");
    }

    List<ChapterWord> chapterWords = chapterWordRepository.findByChapterId(chapterId);
    return chapterWords.stream()
        .map(ChapterWord::getWord)
        .map(wordMapper::toWordResponse)
        .toList();
  }

  public List<ChapterResponseDto> getChaptersByWord(Long wordId, Authentication authentication) {
    // Verify word exists and get its deck
    Word word = wordRepository.findById(wordId)
        .orElseThrow(() -> new EntityNotFoundException("Word not found with id: " + wordId));

    // Check permission to view the deck
    if (!permissionService.canViewDeck(word.getDeck().getId(), authentication)) {
      throw new SecurityException("You do not have permission to view chapters for this word");
    }

    List<ChapterWord> chapterWords = chapterWordRepository.findByWordId(wordId);
    return chapterWords.stream()
        .map(ChapterWord::getChapter)
        .map(chapterMapper::toChapterResponse)
        .toList();
  }

  @Transactional
  public void update(Long chapterId, ChapterUpdateRequestDto request, Authentication authentication) {
    // Check permission
    if (!permissionService.canEditChapter(chapterId, authentication)) {
      throw new SecurityException("You do not have permission to edit this chapter");
    }

    Chapter chapter = chapterRepository.findById(chapterId)
        .orElseThrow(() -> new EntityNotFoundException("Chapter not found with id: " + chapterId));

    Long deckId = chapter.getDeck().getId();

    // Check if title is being changed and if it's unique
    if (!chapter.getTitle().equals(request.title())) {
      if (chapterRepository.existsByDeckIdAndTitle(deckId, request.title())) {
        throw new IllegalArgumentException(
            "A chapter with title '" + request.title() + "' already exists in this deck");
      }
      chapter.setTitle(request.title());
    }

    // Check if orderIndex is being changed and if it's unique
    if (!chapter.getOrderIndex().equals(request.orderIndex())) {
      if (chapterRepository.existsByDeckIdAndOrderIndex(deckId, request.orderIndex())) {
        throw new IllegalArgumentException(
            "A chapter with order index " + request.orderIndex() + " already exists in this deck");
      }
      chapter.setOrderIndex(request.orderIndex());
    }

    chapterRepository.save(chapter);

    // Touch the deck to trigger version increment and lastModifiedDate update
    deckTouchService.touch(chapter.getDeck());
  }

  /**
   * Delete a chapter and unassign all words (words remain in the deck without chapter)
   */
  @Transactional
  public void delete(Long id, Authentication authentication) {
    // Check permission to delete (must be able to edit the chapter)
    if (!permissionService.canEditChapter(id, authentication)) {
      throw new SecurityException("You do not have permission to delete this chapter");
    }

    Chapter chapter = chapterRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Chapter not found with id: " + id));

    // Delete only the chapter-word relations (words remain in the deck)
    chapterWordRepository.deleteByChapterId(id);

    // Delete the chapter
    chapterRepository.delete(chapter);

    // Touch the deck to trigger version increment and lastModifiedDate update
    deckTouchService.touch(chapter.getDeck());
  }

  /**
   * Delete a chapter and cascade delete all associated words and their related data Words that are in other chapters
   * will NOT be deleted
   */
  @Transactional
  public void deleteWithWords(Long id, Authentication authentication) {
    // Check permission to delete (must be able to edit the chapter)
    if (!permissionService.canEditChapter(id, authentication)) {
      throw new SecurityException("You do not have permission to delete this chapter");
    }

    Chapter chapter = chapterRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Chapter not found with id: " + id));

    // Get all words in this chapter
    List<ChapterWord> chapterWords = chapterWordRepository.findByChapterId(id);

    // Delete all chapter-word relations for this chapter first
    chapterWordRepository.deleteByChapterId(id);

    // Check each word if it's still in other chapters
    for (ChapterWord chapterWord : chapterWords) {
      Word word = chapterWord.getWord();

      // Check if this word is still in any other chapter
      List<ChapterWord> otherChapterWords = chapterWordRepository.findByWordId(word.getId());

      // Only delete the word if it's not in any other chapter
      if (otherChapterWords.isEmpty()) {
        // Delete all word-related data (translations, forms, progress)
        wordTranslationRepository.deleteByWordId(word.getId());
        wordFormRepository.deleteByWordId(word.getId());
        wordProgressRepository.deleteByWordId(word.getId());

        // Delete the word itself
        wordRepository.delete(word);
      }
    }

    // Delete the chapter
    chapterRepository.delete(chapter);

    // Touch the deck to trigger version increment and lastModifiedDate update
    deckTouchService.touch(chapter.getDeck());
  }
}
