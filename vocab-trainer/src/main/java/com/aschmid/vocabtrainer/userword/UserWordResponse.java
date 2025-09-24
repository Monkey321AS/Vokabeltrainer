package com.aschmid.vocabtrainer.userword;

import lombok.*;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserWordResponse {
  private Long id;
  private String baseForm;
  private String scriptForm;
  private String transliteration;
  private String partOfSpeech;
  private String notes;
}
