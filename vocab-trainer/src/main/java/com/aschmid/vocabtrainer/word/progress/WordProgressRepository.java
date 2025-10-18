package com.aschmid.vocabtrainer.word.progress;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface WordProgressRepository extends JpaRepository<WordProgress, Long> {

  Optional<WordProgress> findByWordIdAndUserId(Long wordId, Long userId);

  List<WordProgress> findByUserId(Long userId);

  List<WordProgress> findByUserIdAndNextReviewDueLessThanEqual(Long userId, LocalDate date);

  @Query(
      "SELECT wp FROM WordProgress wp WHERE wp.user.id = :userId AND wp.nextReviewDue <= :date ORDER BY wp" +
          ".nextReviewDue ASC")
  List<WordProgress> findDueWordsForUser(@Param("userId") Long userId, @Param("date") LocalDate date);
}
