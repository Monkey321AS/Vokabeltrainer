package com.aschmid.vocabtrainer.common;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public abstract class AbstractWordProgress {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Version
  private Long version;

  @Builder.Default
  @Column(name = "interval_days", nullable = false)
  private Integer intervalDays = 1;

  @Builder.Default
  @Column(name = "ease_factor", nullable = false)
  private Double easeFactor = 2.5;

  @Builder.Default
  @Column(nullable = false)
  private Integer repetitions = 0;

  @Column(name = "last_reviewed")
  private LocalDate lastReviewed;

  @Column(name = "next_review_due")
  private LocalDate nextReviewDue;

  @CreatedDate
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdDate;

  @LastModifiedDate
  @Column(insertable = false)
  private LocalDateTime lastModifiedDate;
}
