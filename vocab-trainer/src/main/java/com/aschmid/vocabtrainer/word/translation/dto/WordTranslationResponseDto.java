package com.aschmid.vocabtrainer.word.translation.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WordTranslationResponseDto {
  private Long id;
  private String translation;
  private String context;
  private Long wordId;
  private LocalDateTime createdDate;
  private LocalDateTime lastModifiedDate;
}

