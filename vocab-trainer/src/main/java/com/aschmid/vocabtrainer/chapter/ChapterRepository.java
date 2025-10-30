package com.aschmid.vocabtrainer.chapter;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChapterRepository extends JpaRepository<Chapter, Long> {

  List<Chapter> findByDeckIdOrderByOrderIndexAsc(Long deckId);

  List<Chapter> findByDeckId(Long deckId);

  boolean existsByDeckIdAndTitle(Long deckId, String title);

  boolean existsByDeckIdAndOrderIndex(Long deckId, Integer orderIndex);
}
