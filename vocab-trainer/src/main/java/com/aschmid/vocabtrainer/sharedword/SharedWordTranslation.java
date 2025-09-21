package com.aschmid.vocabtrainer.sharedword;

import com.aschmid.vocabtrainer.common.AbstractWordTranslation;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "shared_word_translation")
public class SharedWordTranslation extends AbstractWordTranslation {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "shared_word_id", nullable = false)
  private SharedWord sharedWord;
}
