package com.aschmid.vocabtrainer.word.form;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WordFormRepository extends JpaRepository<WordForm, Long> {

  List<WordForm> findByWordId(Long wordId);

  List<WordForm> findByFormType(String formType);

  List<WordForm> findByWordIdAndFormType(Long wordId, String formType);

  void deleteByWordId(Long wordId);
}
