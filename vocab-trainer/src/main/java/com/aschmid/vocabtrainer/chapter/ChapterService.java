package com.aschmid.vocabtrainer.chapter;

import com.aschmid.vocabtrainer.chapter.dto.ChapterMapper;
import com.aschmid.vocabtrainer.chapter.dto.ChapterRequestDto;
import com.aschmid.vocabtrainer.chapter.dto.ChapterResponseDto;
import com.aschmid.vocabtrainer.chapter.word.ChapterWord;
import com.aschmid.vocabtrainer.chapter.word.ChapterWordRepository;
import com.aschmid.vocabtrainer.chapter.word.dto.ChapterWordMapper;
import com.aschmid.vocabtrainer.chapter.word.dto.ChapterWordRequestDto;
import com.aschmid.vocabtrainer.common.PageResponse;
import com.aschmid.vocabtrainer.deck.DeckTouchService;
import com.aschmid.vocabtrainer.word.dto.WordMapper;
import com.aschmid.vocabtrainer.word.dto.WordResponseDto;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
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

  public Long save(ChapterRequestDto request) {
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

  public ChapterResponseDto getById(Long id) {
    Chapter chapter = chapterRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Chapter not found with id: " + id));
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

  public List<ChapterResponseDto> findChaptersByDeck(Long deckId) {
    List<Chapter> chapters = chapterRepository.findByDeckIdOrderByOrderIndexAsc(deckId);
    return chapters.stream()
        .map(chapterMapper::toChapterResponse)
        .toList();
  }

  @Transactional
  public Long addWord(ChapterWordRequestDto request) {
    ChapterWord chapterWord = chapterWordMapper.toChapterWord(request);
    ChapterWord saved = chapterWordRepository.save(chapterWord);

    // Touch the deck to trigger lastModifiedDate update for sync detection
    // We need to load the chapter with its deck to avoid lazy loading issues
    Chapter chapter = chapterRepository.findByIdWithDeck(request.chapterId())
        .orElseThrow(() -> new EntityNotFoundException("Chapter not found with id: " + request.chapterId()));

    deckTouchService.touch(chapter.getDeck());

    return saved.getId();
  }

  public List<WordResponseDto> getWordsByChapter(Long chapterId) {
    // Verify chapter exists
    if (!chapterRepository.existsById(chapterId)) {
      throw new EntityNotFoundException("Chapter not found with id: " + chapterId);
    }

    List<ChapterWord> chapterWords = chapterWordRepository.findByChapterId(chapterId);
    return chapterWords.stream()
        .map(ChapterWord::getWord)
        .map(wordMapper::toWordResponse)
        .toList();
  }
}
