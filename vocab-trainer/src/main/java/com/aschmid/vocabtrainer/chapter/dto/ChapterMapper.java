package com.aschmid.vocabtrainer.chapter.dto;

import com.aschmid.vocabtrainer.chapter.Chapter;
import com.aschmid.vocabtrainer.deck.Deck;
import com.aschmid.vocabtrainer.deck.DeckRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChapterMapper {

  private final DeckRepository deckRepository;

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
    return ChapterResponseDto.builder()
        .id(chapter.getId())
        .deckId(chapter.getDeck() != null ? chapter.getDeck().getId() : null)
        .title(chapter.getTitle())
        .orderIndex(chapter.getOrderIndex())
        .createdDate(chapter.getCreatedDate())
        .lastModifiedDate(chapter.getLastModifiedDate())
        .build();
  }
}
