package com.aschmid.vocabtrainer.userword;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserWordRepository extends JpaRepository<UserWord, Long> {

  @Query("""
         SELECT userWord FROM UserWord userWord WHERE userWord.user.id = :userId
      """
  )
  Page<UserWord> findByUserId(Pageable pageable, Long userId);

  List<UserWord> findByUserIdOrderByCreatedDateDesc(Long userId);

  List<UserWord> findByBaseFormContainingIgnoreCaseAndUserId(String baseForm, Long userId);
}
