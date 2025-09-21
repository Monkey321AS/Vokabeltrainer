package com.aschmid.vocabtrainer.sharedword;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SharedWordRepository extends JpaRepository<SharedWord, Long> {

  List<SharedWord> findByDeckId(Long deckId);

  List<SharedWord> findByDeckIdOrderByCreatedDateDesc(Long deckId);

  List<SharedWord> findByBaseFormContainingIgnoreCaseAndDeckId(String baseForm, Long deckId);
}
