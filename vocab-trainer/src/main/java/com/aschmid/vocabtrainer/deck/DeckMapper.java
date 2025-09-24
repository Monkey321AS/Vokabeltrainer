package com.aschmid.vocabtrainer.deck;

import org.springframework.stereotype.Service;

@Service
public class DeckMapper {

  public Deck toDeck(DeckRequest request) {
    return Deck.builder()
        .id(request.id())
        .title(request.title())
        .description(request.description())
        .isShared(request.isShared() != null ? request.isShared() : false)
        .build();
  }
}
