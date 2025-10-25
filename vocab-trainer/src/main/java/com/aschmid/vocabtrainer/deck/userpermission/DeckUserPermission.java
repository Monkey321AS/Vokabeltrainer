package com.aschmid.vocabtrainer.deck.userpermission;

import com.aschmid.vocabtrainer.deck.Deck;
import com.aschmid.vocabtrainer.deck.DeckRole;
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
@Table(name = "deck_user_permission",
    uniqueConstraints = @UniqueConstraint(columnNames = { "deck_id", "user_id" }))
@EntityListeners(AuditingEntityListener.class)
public class DeckUserPermission {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "deck_id", nullable = false)
  private Deck deck;

  /**
   * Keycloak user ID (subject from JWT token)
   */
  @Column(name = "user_id", nullable = false, length = 100)
  private String userId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private DeckRole role;

  @Column(name = "last_accessed_date")
  private LocalDateTime lastAccessedDate;

  @CreatedDate
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdDate;

  @LastModifiedDate
  @Column(insertable = false)
  private LocalDateTime lastModifiedDate;
}
