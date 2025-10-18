package com.aschmid.vocabtrainer.word.progress;

import com.aschmid.vocabtrainer.common.AbstractWordProgress;
import com.aschmid.vocabtrainer.user.User;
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
@Table(name = "word_progress",
    uniqueConstraints = @UniqueConstraint(columnNames = { "word_id", "user_id" }),
    indexes = {
        @Index(name = "idx_word_progress_user_next_review", columnList = "user_id, next_review_due"),
        @Index(name = "idx_word_progress_word", columnList = "word_id"),
        @Index(name = "idx_word_progress_user", columnList = "user_id")
    })
public class WordProgress extends AbstractWordProgress {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "word_id", nullable = false)
  private Word word;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;
}
