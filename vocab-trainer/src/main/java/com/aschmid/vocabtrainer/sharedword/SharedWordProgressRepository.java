package com.aschmid.vocabtrainer.sharedword;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SharedWordProgressRepository extends JpaRepository<SharedWordProgress, Long> {

  Optional<SharedWordProgress> findBySharedWordIdAndUserId(Long sharedWordId, Long userId);

  List<SharedWordProgress> findByUserId(Long userId);

  List<SharedWordProgress> findByUserIdAndNextReviewDueLessThanEqual(Long userId, LocalDate date);

  @Query(
      "SELECT swp FROM SharedWordProgress swp WHERE swp.user.id = :userId AND swp.nextReviewDue <= :date ORDER BY swp" +
          ".nextReviewDue ASC")
  List<SharedWordProgress> findDueWordsForUser(@Param("userId") Long userId, @Param("date") LocalDate date);
}
