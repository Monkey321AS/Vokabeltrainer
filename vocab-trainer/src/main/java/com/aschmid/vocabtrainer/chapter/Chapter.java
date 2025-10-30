package com.aschmid.vocabtrainer.chapter;

import com.aschmid.vocabtrainer.deck.Deck;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "chapter",
    indexes = {
        @Index(name = "idx_chapter_deck", columnList = "deck_id"),
        @Index(name = "idx_chapter_deck_order", columnList = "deck_id, order_index"),
        @Index(name = "idx_chapter_order", columnList = "order_index")
    },
    uniqueConstraints = {
        @UniqueConstraint(name = "uk_chapter_deck_title", columnNames = { "deck_id", "title" }),
        @UniqueConstraint(name = "uk_chapter_deck_order", columnNames = { "deck_id", "order_index" })
    })
@EntityListeners(AuditingEntityListener.class)
public class Chapter {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "deck_id", nullable = false)
  private Deck deck;

  @Column(nullable = false)
  private String title;

  @Column(name = "order_index", nullable = false)
  private Integer orderIndex;

  @CreatedDate
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdDate;

  @LastModifiedDate
  @Column(insertable = false)
  private LocalDateTime lastModifiedDate;
}
