package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.common.LanguageCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserWordTranslationMapper {

  private final UserWordRepository userWordRepository;

  public UserWordTranslation toUserWordTranslation(UserWordTranslationRequest request) {
    UserWordTranslation.UserWordTranslationBuilder<?, ?> builder = UserWordTranslation.builder()
        .id(request.id())
        .translation(request.translation())
        .language(parseLanguageCode(request.language()))
        .context(request.context());

    if (request.userWordId() != null) {
      UserWord userWord = userWordRepository.findById(request.userWordId())
          .orElseThrow(() -> new IllegalArgumentException("UserWord not found with id: " + request.userWordId()));
      builder.userWord(userWord);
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
