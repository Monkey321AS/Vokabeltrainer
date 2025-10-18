package com.aschmid.vocabtrainer.word.progress.dto;

import com.aschmid.vocabtrainer.user.User;
import com.aschmid.vocabtrainer.user.UserRepository;
import com.aschmid.vocabtrainer.word.Word;
import com.aschmid.vocabtrainer.word.WordRepository;
import com.aschmid.vocabtrainer.word.progress.WordProgress;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class WordProgressMapper {

  private final WordRepository wordRepository;
  private final UserRepository userRepository;

  public WordProgress toWordProgress(WordProgressRequestDto request) {
    WordProgress.WordProgressBuilder<?, ?> builder = WordProgress.builder()
        .id(request.id())
        .repetitions(request.repetitions())
        .easeFactor(request.easeFactor())
        .intervalDays(request.intervalDays())
        .nextReviewDue(request.nextReviewDue() != null ? request.nextReviewDue().toLocalDate() : null)
        .lastReviewed(request.lastReviewed() != null ? request.lastReviewed().toLocalDate() : null);

    if (request.wordId() != null) {
      Word word = wordRepository.findById(request.wordId())
          .orElseThrow(() -> new IllegalArgumentException("Word not found with id: " + request.wordId()));
      builder.word(word);
    }

    if (request.userId() != null) {
      User user = userRepository.findById(request.userId())
          .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + request.userId()));
      builder.user(user);
    }

    return builder.build();
  }
}
