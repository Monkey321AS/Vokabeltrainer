package com.aschmid.vocabtrainer.userword;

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
        .context(request.context());

    if (request.userWordId() != null) {
      UserWord userWord = userWordRepository.findById(request.userWordId())
          .orElseThrow(() -> new IllegalArgumentException("UserWord not found with id: " + request.userWordId()));
      builder.userWord(userWord);
    }

    return builder.build();
  }
}
