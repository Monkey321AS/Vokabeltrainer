package com.aschmid.vocabtrainer.userword;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WordRepository extends JpaRepository<Word, Long> {

  @Query("""
         SELECT word FROM Word word WHERE word.deck.id = :deckId
      """
  )
  Page<Word> findByDeckId(Pageable pageable, Long deckId);

  List<Word> findByDeckIdOrderByCreatedDateDesc(Long deckId);

  List<Word> findByBaseFormContainingIgnoreCaseAndDeckId(String baseForm, Long deckId);
}
