package com.aschmid.vocabtrainer.word.form.dto;

import com.aschmid.vocabtrainer.common.WordFormType;
import com.aschmid.vocabtrainer.word.Word;
import com.aschmid.vocabtrainer.word.WordRepository;
import com.aschmid.vocabtrainer.word.form.WordForm;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WordFormMapper {

  private final WordRepository wordRepository;

  public WordForm toWordForm(WordFormRequestDto request) {
    WordForm.WordFormBuilder<?, ?> builder = WordForm.builder()
        .id(request.id())
        .formValue(request.form())
        .formType(parseFormType(request.formType()).name());

    if (request.wordId() != null) {
      Word word = wordRepository.findById(request.wordId())
          .orElseThrow(() -> new IllegalArgumentException("Word not found with id: " + request.wordId()));
      builder.word(word);
    }

    return builder.build();
  }

  private WordFormType parseFormType(String formType) {
    if (formType == null || formType.trim().isEmpty()) {
      return WordFormType.OTHER;
    }

    try {
      return WordFormType.valueOf(formType.trim().toUpperCase());
    } catch (IllegalArgumentException e) {
      String normalized = formType.trim().toLowerCase();
      return switch (normalized) {
        case "singular" -> WordFormType.SINGULAR;
        case "plural" -> WordFormType.PLURAL;
        case "present" -> WordFormType.PRESENT;
        case "past" -> WordFormType.PAST;
        case "future" -> WordFormType.FUTURE;
        case "participle" -> WordFormType.PARTICIPLE;
        case "infinitive" -> WordFormType.INFINITIVE;
        case "comparative" -> WordFormType.COMPARATIVE;
        case "superlative" -> WordFormType.SUPERLATIVE;
        default -> WordFormType.OTHER;
      };
    }
  }
}
