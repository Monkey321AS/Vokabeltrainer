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

  Optional<WordProgress> findByWordIdAndUserId(Long wordId, String userId);

  List<WordProgress> findByUserId(String userId);

  List<WordProgress> findByUserIdAndNextReviewDueLessThanEqual(String userId, LocalDate date);

  @Query(
      "SELECT wp FROM WordProgress wp WHERE wp.userId = :userId AND wp.nextReviewDue <= :date ORDER BY wp" +
          ".nextReviewDue ASC")
  List<WordProgress> findDueWordsForUser(@Param("userId") String userId, @Param("date") LocalDate date);

  @Query("SELECT wp FROM WordProgress wp WHERE wp.userId = :userId AND wp.word.deck.id = :deckId AND wp" +
      ".lastReviewed IS NULL ORDER BY wp.word.createdDate ASC")
  List<WordProgress> findNewWordsByDeck(@Param("userId") String userId, @Param("deckId") Long deckId);

  @Query("SELECT wp FROM WordProgress wp WHERE wp.userId = :userId AND wp.word.deck.id = :deckId AND wp" +
      ".nextReviewDue <= :date ORDER BY wp.nextReviewDue ASC")
  List<WordProgress> findDueWordsByDeck(@Param("userId") String userId, @Param("deckId") Long deckId,
      @Param("date") LocalDate date);

  @Query("SELECT wp FROM WordProgress wp JOIN com.aschmid.vocabtrainer.chapter.word.ChapterWord cw ON cw.word" +
      ".id = wp.word.id WHERE wp.userId = :userId AND cw.chapter.id = :chapterId AND wp.nextReviewDue <= " +
      ":date ORDER BY wp.nextReviewDue ASC")
  List<WordProgress> findDueWordsByChapter(@Param("userId") String userId, @Param("chapterId") Long chapterId,
      @Param("date") LocalDate date);

  @Query("SELECT wp FROM WordProgress wp WHERE wp.userId = :userId AND wp.word.deck.id = :deckId ORDER BY wp" +
      ".lastReviewed ASC NULLS FIRST, wp.word.createdDate ASC")
  List<WordProgress> findAllWordsByDeck(@Param("userId") String userId, @Param("deckId") Long deckId);

  @Query("SELECT COUNT(wp) FROM WordProgress wp WHERE wp.userId = :userId AND wp.word.deck.id = :deckId AND wp" +
      ".lastReviewed IS NULL")
  long countNewWordsByDeck(@Param("userId") String userId, @Param("deckId") Long deckId);

  @Query("SELECT COUNT(wp) FROM WordProgress wp WHERE wp.userId = :userId AND wp.word.deck.id = :deckId AND wp" +
      ".nextReviewDue <= :date")
  long countDueWordsByDeck(@Param("userId") String userId, @Param("deckId") Long deckId,
      @Param("date") LocalDate date);

  @Query("SELECT COUNT(wp) FROM WordProgress wp WHERE wp.userId = :userId AND wp.word.deck.id = :deckId")
  long countAllWordsByDeck(@Param("userId") String userId, @Param("deckId") Long deckId);

  void deleteByWordId(Long wordId);
}
