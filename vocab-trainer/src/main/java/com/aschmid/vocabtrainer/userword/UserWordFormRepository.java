package com.aschmid.vocabtrainer.userword;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserWordFormRepository extends JpaRepository<UserWordForm, Long> {

  List<UserWordForm> findByUserWordId(Long userWordId);

  List<UserWordForm> findByFormType(String formType);

  List<UserWordForm> findByUserWordIdAndFormType(Long userWordId, String formType);
}
