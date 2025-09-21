package com.aschmid.vocabtrainer.common;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDate;
import java.time.LocalDateTime;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
public abstract class AbstractWordProgress {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Version
  private Long version;

  @Column(name = "interval_days", nullable = false)
  private Integer intervalDays = 1;

  @Column(name = "ease_factor", nullable = false)
  private Float easeFactor = 2.5f;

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
