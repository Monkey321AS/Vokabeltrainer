package com.aschmid.vocabtrainer.chapter;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChapterSharedWordRepository extends JpaRepository<ChapterSharedWord, Long> {

  List<ChapterSharedWord> findByChapterId(Long chapterId);

  List<ChapterSharedWord> findBySharedWordId(Long sharedWordId);

  void deleteByChapterIdAndSharedWordId(Long chapterId, Long sharedWordId);
}
