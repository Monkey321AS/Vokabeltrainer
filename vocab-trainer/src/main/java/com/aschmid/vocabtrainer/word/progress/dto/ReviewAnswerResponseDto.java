package com.aschmid.vocabtrainer.word.progress.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReviewAnswerResponseDto {

  /**
   * True if all answers were correct
   */
  private Boolean allCorrect;

  /**
   * List of user answers with their correctness status
   */
  private List<AnswerResult> results;

  /**
   * The correct answers (shown when user made mistakes)
   */
  private List<String> correctAnswers;

  /**
   * New interval in days after this review
   */
  private Integer newIntervalDays;

  @Data
  @Builder
  @AllArgsConstructor
  @NoArgsConstructor
  public static class AnswerResult {
    /**
     * The user's answer
     */
    private String userAnswer;

    /**
     * Whether this answer was correct
     */
    private Boolean correct;

    /**
     * The correct answer (if user was wrong)
     */
    private String correctAnswer;
  }
}

