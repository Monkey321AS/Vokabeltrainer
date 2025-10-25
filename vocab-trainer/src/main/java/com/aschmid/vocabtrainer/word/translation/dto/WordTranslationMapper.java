package com.aschmid.vocabtrainer.word.translation.dto;

import com.aschmid.vocabtrainer.word.Word;
import com.aschmid.vocabtrainer.word.WordRepository;
import com.aschmid.vocabtrainer.word.translation.WordTranslation;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WordTranslationMapper {

  private final WordRepository wordRepository;

  public WordTranslation toWordTranslation(WordTranslationRequestDto request) {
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

  public WordTranslationResponseDto toWordTranslationResponse(WordTranslation wordTranslation) {
    return WordTranslationResponseDto.builder()
        .id(wordTranslation.getId())
        .translation(wordTranslation.getTranslation())
        .context(wordTranslation.getContext())
        .wordId(wordTranslation.getWord() != null ? wordTranslation.getWord().getId() : null)
        .createdDate(wordTranslation.getCreatedDate())
        .lastModifiedDate(wordTranslation.getLastModifiedDate())
        .build();
  }
}
