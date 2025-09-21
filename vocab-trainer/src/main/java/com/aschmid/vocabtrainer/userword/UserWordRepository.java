package com.aschmid.vocabtrainer.userword;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserWordRepository extends JpaRepository<UserWord, Long> {

  List<UserWord> findByUserId(Long userId);

  List<UserWord> findByUserIdOrderByCreatedDateDesc(Long userId);

  List<UserWord> findByBaseFormContainingIgnoreCaseAndUserId(String baseForm, Long userId);
}
