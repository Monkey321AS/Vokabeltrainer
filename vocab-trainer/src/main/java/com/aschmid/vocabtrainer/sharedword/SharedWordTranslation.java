package com.aschmid.vocabtrainer.sharedword;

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
@Table(name = "shared_word_translation",
    indexes = {
        @Index(name = "idx_shared_word_translation_language", columnList = "language"),
        @Index(name = "idx_shared_word_translation_word_lang", columnList = "shared_word_id, language"),
        @Index(name = "idx_shared_word_translation_shared_word", columnList = "shared_word_id")
    })
public class SharedWordTranslation extends AbstractWordTranslation {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "shared_word_id", nullable = false)
  private SharedWord sharedWord;
}
