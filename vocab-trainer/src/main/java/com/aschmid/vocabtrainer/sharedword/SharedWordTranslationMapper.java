package com.aschmid.vocabtrainer.sharedword;

import com.aschmid.vocabtrainer.common.LanguageCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SharedWordTranslationMapper {

  private final SharedWordRepository sharedWordRepository;

  public SharedWordTranslation toSharedWordTranslation(SharedWordTranslationRequest request) {
    SharedWordTranslation.SharedWordTranslationBuilder<?, ?> builder = SharedWordTranslation.builder()
        .id(request.id())
        .translation(request.translation())
        .language(parseLanguageCode(request.language()))
        .context(request.context());

    if (request.sharedWordId() != null) {
      SharedWord sharedWord = sharedWordRepository.findById(request.sharedWordId())
          .orElseThrow(() -> new IllegalArgumentException("SharedWord not found with id: " + request.sharedWordId()));
      builder.sharedWord(sharedWord);
    }

    return builder.build();
  }

  private LanguageCode parseLanguageCode(String language) {
    if (language == null || language.trim().isEmpty()) {
      return LanguageCode.ENG; // Default to English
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
      // Fallback to English if not found
      return LanguageCode.ENG;
    }
  }
}
