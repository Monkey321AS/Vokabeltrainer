package com.aschmid.vocabtrainer.userword;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserWordTranslationRepository extends JpaRepository<UserWordTranslation, Long> {

  List<UserWordTranslation> findByUserWordId(Long userWordId);
}
