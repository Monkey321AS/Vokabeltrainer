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
@Table(name = "word_translation",
    indexes = {
        @Index(name = "idx_word_translation_word", columnList = "word_id")
    })
public class WordTranslation extends AbstractWordTranslation {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "word_id", nullable = false)
  private Word word;
}
