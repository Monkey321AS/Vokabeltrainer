package com.aschmid.vocabtrainer.word.progress.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReviewQuestionDto {

  /**
   * The ID of the word being reviewed
   */
  private Long wordId;

  /**
   * The property of the word that should be queried (e.g., translation or script form)
   */
  private String queryProperty;

  /**
   * The value to be displayed as the question
   */
  private String queryValue;

  /**
   * The number of possible translations/answers for this word
   */
  private Integer translationCount;
}

