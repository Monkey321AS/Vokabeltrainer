package com.aschmid.vocabtrainer.deck.dto;

import com.aschmid.vocabtrainer.common.LanguageCode;
import com.aschmid.vocabtrainer.deck.Deck;
import org.springframework.stereotype.Service;

@Service
public class DeckMapper {

  public Deck toDeck(DeckRequestDto request) {
    return Deck.builder()
        .title(request.title())
        .description(request.description())
        .language(parseLanguageCode(request.language()))
        .isShared(request.isShared() != null ? request.isShared() : false)
        .build();
  }

  private LanguageCode parseLanguageCode(String language) {
    if (language == null || language.trim().isEmpty()) {
      return LanguageCode.UND;
    }

    try {
      return LanguageCode.valueOf(language.trim().toUpperCase());
    } catch (IllegalArgumentException e) {
      // Try to parse by ISO code
      String normalized = language.trim().toLowerCase();
      for (LanguageCode langCode : LanguageCode.values()) {
        if (langCode.getCode().equals(normalized)) {
          return langCode;
        }
      }
      return LanguageCode.UND;
    }
  }

  public DeckResponseDto toDeckResponse(Deck deck) {
    return DeckResponseDto.builder()
        .id(deck.getId())
        .title(deck.getTitle())
        .description(deck.getDescription())
        .language(deck.getLanguage() != null ? deck.getLanguage().getCode() : null)
        .isShared(deck.getIsShared())
        .createdBy(deck.getCreatedBy() != null ? deck.getCreatedBy().getId() : null)
        .createdDate(deck.getCreatedDate())
        .lastModifiedDate(deck.getLastModifiedDate())
        .build();
  }
}
