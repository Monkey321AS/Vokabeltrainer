package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.common.AbstractWordProgress;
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
@Table(name = "user_word_progress",
    uniqueConstraints = @UniqueConstraint(columnNames = { "user_word_id" }),
    indexes = {
        @Index(name = "idx_user_word_progress_next_review", columnList = "next_review_due"),
        @Index(name = "idx_user_word_progress_user_word", columnList = "user_word_id")
    })
public class UserWordProgress extends AbstractWordProgress {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_word_id", nullable = false)
  private UserWord userWord;
}
