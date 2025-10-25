package com.aschmid.vocabtrainer.deck;

import com.aschmid.vocabtrainer.common.LanguageCode;
import com.aschmid.vocabtrainer.common.LanguageCodeConverter;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedBy;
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
@Table(name = "deck")
@EntityListeners(AuditingEntityListener.class)
public class Deck {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String title;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Column(nullable = false, length = 3)
  @Convert(converter = LanguageCodeConverter.class)
  private LanguageCode language;

  @Builder.Default
  @Column(name = "is_shared")
  private Boolean isShared = false;

  /**
   * Keycloak user ID (subject from JWT token)
   */
  @CreatedBy
  @Column(name = "created_by", nullable = false, length = 100)
  private String createdBy;

  @CreatedDate
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdDate;

  @LastModifiedDate
  @Column(insertable = false)
  private LocalDateTime lastModifiedDate;

  @Version
  @Column(name = "version")
  private Long version;
}
