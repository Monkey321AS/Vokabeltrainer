package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.common.WordFormType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserWordFormMapper {

  private final UserWordRepository userWordRepository;

  public UserWordForm toUserWordForm(UserWordFormRequest request) {
    UserWordForm.UserWordFormBuilder<?, ?> builder = UserWordForm.builder()
        .id(request.id())
        .formValue(request.form())
        .formType(parseFormType(request.formType()).name());

    if (request.userWordId() != null) {
      UserWord userWord = userWordRepository.findById(request.userWordId())
          .orElseThrow(() -> new IllegalArgumentException("UserWord not found with id: " + request.userWordId()));
      builder.userWord(userWord);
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
