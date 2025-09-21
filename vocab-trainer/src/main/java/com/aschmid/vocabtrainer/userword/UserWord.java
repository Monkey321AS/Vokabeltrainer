package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.common.AbstractWord;
import com.aschmid.vocabtrainer.user.User;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "user_word")
public class UserWord extends AbstractWord {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id", nullable = false)
  private User user;
}
