package com.aschmid.vocabtrainer.word.translation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WordTranslationRepository extends JpaRepository<WordTranslation, Long> {

  List<WordTranslation> findByWordId(Long wordId);

  void deleteByWordId(Long wordId);
}
