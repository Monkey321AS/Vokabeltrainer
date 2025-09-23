package com.aschmid.vocabtrainer.sharedword;

import com.aschmid.vocabtrainer.common.AbstractWordForm;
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
@Table(name = "shared_word_form",
    indexes = {
        @Index(name = "idx_shared_word_form_shared_word", columnList = "shared_word_id"),
        @Index(name = "idx_shared_word_form_type", columnList = "form_type"),
        @Index(name = "idx_shared_word_form_shared_word_type", columnList = "shared_word_id, form_type")
    })
public class SharedWordForm extends AbstractWordForm {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "shared_word_id", nullable = false)
  private SharedWord sharedWord;
}
