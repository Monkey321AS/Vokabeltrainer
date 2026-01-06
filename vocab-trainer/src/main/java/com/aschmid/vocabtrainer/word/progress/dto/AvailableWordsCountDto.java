package com.aschmid.vocabtrainer.word.progress.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Available word counts for different learning modes")
public class AvailableWordsCountDto {

  @Schema(description = "Number of new words (never reviewed)", example = "5")
  private Long newWordsCount;

  @Schema(description = "Number of words due for review", example = "10")
  private Long dueWordsCount;

  @Schema(description = "Total number of words in deck", example = "50")
  private Long totalWordsCount;
}

