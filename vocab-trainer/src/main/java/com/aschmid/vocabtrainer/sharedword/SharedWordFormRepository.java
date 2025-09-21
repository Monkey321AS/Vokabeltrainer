package com.aschmid.vocabtrainer.sharedword;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SharedWordFormRepository extends JpaRepository<SharedWordForm, Long> {

  List<SharedWordForm> findBySharedWordId(Long sharedWordId);

  List<SharedWordForm> findByFormType(String formType);

  List<SharedWordForm> findBySharedWordIdAndFormType(Long sharedWordId, String formType);
}
