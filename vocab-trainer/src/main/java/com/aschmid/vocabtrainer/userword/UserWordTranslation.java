package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.common.AbstractWordTranslation;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "user_word_translation")
public class UserWordTranslation extends AbstractWordTranslation {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_word_id", nullable = false)
  private UserWord userWord;
}
