package com.aschmid.vocabtrainer.chapter;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Long> {

  List<Chapter> findByDeckIdOrderByOrderIndexAsc(Long deckId);

  List<Chapter> findByDeckId(Long deckId);

  boolean existsByDeckIdAndTitle(Long deckId, String title);

  boolean existsByDeckIdAndOrderIndex(Long deckId, Integer orderIndex);

  @Query("SELECT c FROM Chapter c JOIN FETCH c.deck WHERE c.id = :id")
  Optional<Chapter> findByIdWithDeck(@Param("id") Long id);
}
