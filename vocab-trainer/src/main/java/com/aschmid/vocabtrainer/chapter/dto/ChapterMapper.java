package com.aschmid.vocabtrainer.chapter.dto;

import com.aschmid.vocabtrainer.chapter.Chapter;
import com.aschmid.vocabtrainer.chapter.word.ChapterWordRepository;
import com.aschmid.vocabtrainer.deck.Deck;
import com.aschmid.vocabtrainer.deck.DeckRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChapterMapper {

  private final DeckRepository deckRepository;
  private final ChapterWordRepository chapterWordRepository;

  public Chapter toChapter(ChapterRequestDto request) {
    Chapter.ChapterBuilder builder = Chapter.builder()
        .title(request.title())
        .orderIndex(request.orderIndex());

    if (request.deckId() != null) {
      Deck deck = deckRepository.findById(request.deckId())
          .orElseThrow(() -> new IllegalArgumentException("Deck not found with id: " + request.deckId()));
      builder.deck(deck);
    }

    return builder.build();
  }

  public ChapterResponseDto toChapterResponse(Chapter chapter) {
    int wordCount = 0;
    if (chapter.getId() != null) {
      wordCount = chapterWordRepository.findByChapterId(chapter.getId()).size();
    }

    return ChapterResponseDto.builder()
        .id(chapter.getId())
        .deckId(chapter.getDeck() != null ? chapter.getDeck().getId() : null)
        .title(chapter.getTitle())
        .orderIndex(chapter.getOrderIndex())
        .wordCount(wordCount)
        .createdDate(chapter.getCreatedDate())
        .lastModifiedDate(chapter.getLastModifiedDate())
        .build();
  }
}
