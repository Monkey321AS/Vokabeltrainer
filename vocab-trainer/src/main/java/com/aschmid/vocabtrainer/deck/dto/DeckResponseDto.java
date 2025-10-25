package com.aschmid.vocabtrainer.deck.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeckResponseDto {
  private Long id;
  private String title;
  private String description;
  private String language;
  private Boolean isShared;
  private String createdBy;
  private LocalDateTime createdDate;
  private LocalDateTime lastModifiedDate;
}
