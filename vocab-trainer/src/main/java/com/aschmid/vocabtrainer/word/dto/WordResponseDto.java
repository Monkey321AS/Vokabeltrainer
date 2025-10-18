package com.aschmid.vocabtrainer.word.dto;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class WordResponseDto {
  private Long id;
  private String baseForm;
  private String scriptForm;
  private String transliteration;
  private String partOfSpeech;
  private String notes;
  private Long deckId;
}
