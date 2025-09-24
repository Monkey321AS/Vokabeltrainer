package com.aschmid.vocabtrainer.userword;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserWordProgressMapper {

  private final UserWordRepository userWordRepository;

  public UserWordProgress toUserWordProgress(UserWordProgressRequest request) {
    UserWordProgress.UserWordProgressBuilder<?, ?> builder = UserWordProgress.builder()
        .id(request.id())
        .repetitions(request.repetitions())
        .easeFactor(request.easeFactor())
        .intervalDays(request.intervalDays())
        .nextReviewDue(request.nextReviewDue() != null ? request.nextReviewDue().toLocalDate() : null)
        .lastReviewed(request.lastReviewed() != null ? request.lastReviewed().toLocalDate() : null);

    if (request.userWordId() != null) {
      UserWord userWord = userWordRepository.findById(request.userWordId())
          .orElseThrow(() -> new IllegalArgumentException("UserWord not found with id: " + request.userWordId()));
      builder.userWord(userWord);
    }

    return builder.build();
  }
}
