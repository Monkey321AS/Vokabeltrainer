package com.aschmid.vocabtrainer.sharedword;

import com.aschmid.vocabtrainer.user.User;
import com.aschmid.vocabtrainer.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SharedWordProgressMapper {

  private final SharedWordRepository sharedWordRepository;
  private final UserRepository userRepository;

  public SharedWordProgress toSharedWordProgress(SharedWordProgressRequest request) {
    SharedWordProgress.SharedWordProgressBuilder<?, ?> builder = SharedWordProgress.builder()
        .id(request.id())
        .repetitions(request.repetitions())
        .easeFactor(request.easeFactor())
        .intervalDays(request.intervalDays())
        .nextReviewDue(request.nextReviewDue() != null ? request.nextReviewDue().toLocalDate() : null)
        .lastReviewed(request.lastReviewed() != null ? request.lastReviewed().toLocalDate() : null);

    if (request.sharedWordId() != null) {
      SharedWord sharedWord = sharedWordRepository.findById(request.sharedWordId())
          .orElseThrow(() -> new IllegalArgumentException("SharedWord not found with id: " + request.sharedWordId()));
      builder.sharedWord(sharedWord);
    }

    if (request.userId() != null) {
      User user = userRepository.findById(request.userId())
          .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + request.userId()));
      builder.user(user);
    }

    return builder.build();
  }
}
