package com.aschmid.vocabtrainer.sharedword;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SharedWordTranslationRepository extends JpaRepository<SharedWordTranslation, Long> {

  List<SharedWordTranslation> findBySharedWordId(Long sharedWordId);
}
