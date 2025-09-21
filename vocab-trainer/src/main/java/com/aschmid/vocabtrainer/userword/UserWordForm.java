package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.common.AbstractWordForm;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "user_word_form")
public class UserWordForm extends AbstractWordForm {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_word_id", nullable = false)
  private UserWord userWord;
}
