package com.aschmid.vocabtrainer.chapter;

import com.aschmid.vocabtrainer.deck.Deck;
import com.aschmid.vocabtrainer.deck.DeckRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChapterMapper {

  private final DeckRepository deckRepository;

  public Chapter toChapter(ChapterRequest request) {
    Chapter.ChapterBuilder builder = Chapter.builder()
        .id(request.id())
        .title(request.title())
        .orderIndex(request.orderIndex());

    if (request.deckId() != null) {
      Deck deck = deckRepository.findById(request.deckId())
          .orElseThrow(() -> new IllegalArgumentException("Deck not found with id: " + request.deckId()));
      builder.deck(deck);
    }

    return builder.build();
  }
}
