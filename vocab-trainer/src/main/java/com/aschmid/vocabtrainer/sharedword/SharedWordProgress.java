package com.aschmid.vocabtrainer.sharedword;

import com.aschmid.vocabtrainer.common.AbstractWordProgress;
import com.aschmid.vocabtrainer.user.User;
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
@Table(name = "shared_word_progress",
    uniqueConstraints = @UniqueConstraint(columnNames = { "shared_word_id", "user_id" }),
    indexes = {
        @Index(name = "idx_shared_word_progress_user_next_review", columnList = "user_id, next_review_due"),
        @Index(name = "idx_shared_word_progress_shared_word", columnList = "shared_word_id"),
        @Index(name = "idx_shared_word_progress_user", columnList = "user_id")
    })
public class SharedWordProgress extends AbstractWordProgress {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "shared_word_id", nullable = false)
  private SharedWord sharedWord;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;
}
