package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.common.AbstractWordProgress;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "user_word_progress",
    uniqueConstraints = @UniqueConstraint(columnNames = { "user_word_id" }))
public class UserWordProgress extends AbstractWordProgress {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_word_id", nullable = false)
  private UserWord userWord;
}
