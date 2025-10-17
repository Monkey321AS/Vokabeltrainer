package com.aschmid.vocabtrainer.sharedword;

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
        .context(request.context());

    if (request.sharedWordId() != null) {
      SharedWord sharedWord = sharedWordRepository.findById(request.sharedWordId())
          .orElseThrow(() -> new IllegalArgumentException("SharedWord not found with id: " + request.sharedWordId()));
      builder.sharedWord(sharedWord);
    }

    return builder.build();
  }
}
