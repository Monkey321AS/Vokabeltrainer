package com.aschmid.vocabtrainer.word.progress.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Request to get next practice word with excluded word IDs")
public class PracticeWordRequestDto {

  @Schema(description = "List of word IDs that have already been seen in this practice session", example = "[1, 2, 3]")
  private List<Long> excludeWordIds;
}

