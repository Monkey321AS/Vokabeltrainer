package com.aschmid.vocabtrainer.chapter.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ChapterResponseDto {
  private Long id;
  private Long deckId;
  private String title;
  private Integer orderIndex;
  private Integer wordCount;
  private LocalDateTime createdDate;
  private LocalDateTime lastModifiedDate;
}
