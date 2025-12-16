package com.aschmid.vocabtrainer.word.progress.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ReviewAnswerRequestDto {

  @NotNull(message = "1001")
  private Long wordId;

  @NotNull(message = "1002")
  private String queryProperty;

  @NotEmpty(message = "1003")
  private List<String> answers;
}
