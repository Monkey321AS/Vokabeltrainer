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
  private String createdBy;  // User ID (UUID)
  private String createdByUsername;  // Username for display (not stored in DB)
  private LocalDateTime createdDate;
  private LocalDateTime lastModifiedDate;
  private Long version;
}
