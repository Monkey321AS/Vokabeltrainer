package com.aschmid.vocabtrainer.sharedword;

import com.aschmid.vocabtrainer.common.WordFormType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SharedWordFormMapper {

  private final SharedWordRepository sharedWordRepository;

  public SharedWordForm toSharedWordForm(SharedWordFormRequest request) {
    SharedWordForm.SharedWordFormBuilder<?, ?> builder = SharedWordForm.builder()
        .id(request.id())
        .formValue(request.form())
        .formType(parseFormType(request.formType()).name());

    if (request.sharedWordId() != null) {
      SharedWord sharedWord = sharedWordRepository.findById(request.sharedWordId())
          .orElseThrow(() -> new IllegalArgumentException("SharedWord not found with id: " + request.sharedWordId()));
      builder.sharedWord(sharedWord);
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
