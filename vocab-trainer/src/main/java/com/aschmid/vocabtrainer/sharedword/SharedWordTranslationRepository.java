package com.aschmid.vocabtrainer.sharedword;

import com.aschmid.vocabtrainer.common.LanguageCode;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SharedWordTranslationRepository extends JpaRepository<SharedWordTranslation, Long> {

  List<SharedWordTranslation> findBySharedWordId(Long sharedWordId);

  List<SharedWordTranslation> findByLanguage(LanguageCode language);

  List<SharedWordTranslation> findBySharedWordIdAndLanguage(Long sharedWordId, LanguageCode language);
}
