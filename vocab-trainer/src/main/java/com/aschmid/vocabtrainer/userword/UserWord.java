package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.common.AbstractWord;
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
@Table(name = "user_word",
    indexes = {
        @Index(name = "idx_user_word_user", columnList = "user_id"),
        @Index(name = "idx_user_word_user_created", columnList = "user_id, created_date"),
        @Index(name = "idx_user_word_base_form", columnList = "base_form")
    })
public class UserWord extends AbstractWord {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;
}
