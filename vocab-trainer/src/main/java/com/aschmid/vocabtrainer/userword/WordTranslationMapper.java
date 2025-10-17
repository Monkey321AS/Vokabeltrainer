package com.aschmid.vocabtrainer.userword;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WordTranslationMapper {

  private final WordRepository wordRepository;

  public WordTranslation toWordTranslation(WordTranslationRequest request) {
    WordTranslation.WordTranslationBuilder<?, ?> builder = WordTranslation.builder()
        .id(request.id())
        .translation(request.translation())
        .context(request.context());

    if (request.wordId() != null) {
      Word word = wordRepository.findById(request.wordId())
          .orElseThrow(() -> new IllegalArgumentException("Word not found with id: " + request.wordId()));
      builder.word(word);
    }

    return builder.build();
  }
}
