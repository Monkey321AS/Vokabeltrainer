package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.common.AbstractWord;
import com.aschmid.vocabtrainer.deck.Deck;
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
@Table(name = "word",
    indexes = {
        @Index(name = "idx_word_deck", columnList = "deck_id"),
        @Index(name = "idx_word_deck_created", columnList = "deck_id, created_date"),
        @Index(name = "idx_word_base_form", columnList = "base_form")
    })
public class Word extends AbstractWord {

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "deck_id", nullable = false)
  private Deck deck;
}
