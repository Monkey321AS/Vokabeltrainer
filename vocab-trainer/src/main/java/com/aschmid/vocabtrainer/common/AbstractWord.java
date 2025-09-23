package com.aschmid.vocabtrainer.common;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@SuperBuilder
@AllArgsConstructor
@NoArgsConstructor
public abstract class AbstractWord {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // The word in its base form (e.g., infinitive for verbs, singular for nouns)
  @Column(name = "base_form", nullable = false)
  private String baseForm;

  // The word in its original script (if applicable)
  @Column(name = "script_form")
  private String scriptForm;

  // A phonetic or romanized representation of the word
  @Column(name = "transliteration")
  private String transliteration;

  // Type of the word (e.g., noun, verb, adjective)
  @Enumerated(EnumType.STRING)
  @Column(name = "part_of_speech")
  private PartOfSpeech partOfSpeech;

  @Column(columnDefinition = "TEXT")
  private String notes;

  @CreatedDate
  @Column(nullable = false, updatable = false)
  private LocalDateTime createdDate;

  @LastModifiedDate
  @Column(insertable = false)
  private LocalDateTime lastModifiedDate;
}
