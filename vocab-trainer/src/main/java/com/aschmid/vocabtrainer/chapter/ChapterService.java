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
import com.aschmid.vocabtrainer.word.dto.WordMapper;
import com.aschmid.vocabtrainer.word.dto.WordResponseDto;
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
}
