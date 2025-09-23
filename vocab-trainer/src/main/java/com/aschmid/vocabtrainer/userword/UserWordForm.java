package com.aschmid.vocabtrainer.userword;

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
@Table(name = "user_word_form",
    indexes = {
        @Index(name = "idx_user_word_form_type", columnList = "form_type"),
        @Index(name = "idx_user_word_form_user_word", columnList = "user_word_id"),
        @Index(name = "idx_user_word_form_word_type", columnList = "user_word_id, form_type")
    })
public class UserWordForm extends AbstractWordForm {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_word_id", nullable = false)
  private UserWord userWord;
}
