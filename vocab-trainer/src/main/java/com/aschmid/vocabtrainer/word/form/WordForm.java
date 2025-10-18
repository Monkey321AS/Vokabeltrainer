package com.aschmid.vocabtrainer.word.form;

import com.aschmid.vocabtrainer.common.AbstractWordForm;
import com.aschmid.vocabtrainer.word.Word;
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
@Table(name = "word_form",
    indexes = {
        @Index(name = "idx_word_form_word", columnList = "word_id")
    })
public class WordForm extends AbstractWordForm {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "word_id", nullable = false)
  private Word word;
}
