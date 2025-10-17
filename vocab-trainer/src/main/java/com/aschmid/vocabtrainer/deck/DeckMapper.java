package com.aschmid.vocabtrainer.deck;

import com.aschmid.vocabtrainer.common.LanguageCode;
import org.springframework.stereotype.Service;

@Service
public class DeckMapper {

  public Deck toDeck(DeckRequest request) {
    return Deck.builder()
        .id(request.id())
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
}
