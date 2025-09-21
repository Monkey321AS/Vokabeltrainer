package com.aschmid.vocabtrainer.sharedword;

import com.aschmid.vocabtrainer.common.AbstractWordForm;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "shared_word_form")
public class SharedWordForm extends AbstractWordForm {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "shared_word_id", nullable = false)
  private SharedWord sharedWord;
}
