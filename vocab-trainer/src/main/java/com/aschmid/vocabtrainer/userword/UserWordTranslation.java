package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.common.AbstractWordTranslation;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "user_word_translation",
    indexes = {
        @Index(name = "idx_user_word_translation_language", columnList = "language"),
        @Index(name = "idx_user_word_translation_word_lang", columnList = "user_word_id, language"),
        @Index(name = "idx_user_word_translation_user_word", columnList = "user_word_id")
    })
public class UserWordTranslation extends AbstractWordTranslation {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_word_id", nullable = false)
  private UserWord userWord;
}
