package com.aschmid.vocabtrainer.userword;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserWordProgressRepository extends JpaRepository<UserWordProgress, Long> {

  Optional<UserWordProgress> findByUserWordId(Long userWordId);

  List<UserWordProgress> findByUserWordUserId(Long userId);

  List<UserWordProgress> findByUserWordUserIdAndNextReviewDueLessThanEqual(Long userId, LocalDate date);

  @Query(
      "SELECT uwp FROM UserWordProgress uwp WHERE uwp.userWord.user.id = :userId AND uwp.nextReviewDue <= :date ORDER" +
          " BY uwp.nextReviewDue ASC")
  List<UserWordProgress> findDueWordsForUser(@Param("userId") Long userId, @Param("date") LocalDate date);
}
