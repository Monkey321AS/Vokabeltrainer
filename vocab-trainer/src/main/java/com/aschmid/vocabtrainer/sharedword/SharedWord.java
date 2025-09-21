package com.aschmid.vocabtrainer.sharedword;

import com.aschmid.vocabtrainer.common.AbstractWord;
import com.aschmid.vocabtrainer.deck.Deck;
import jakarta.persistence.*;
import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "shared_word")
public class SharedWord extends AbstractWord {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "deck_id", nullable = false)
  private Deck deck;
}
