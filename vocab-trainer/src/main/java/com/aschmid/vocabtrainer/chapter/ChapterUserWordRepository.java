package com.aschmid.vocabtrainer.chapter;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChapterUserWordRepository extends JpaRepository<ChapterUserWord, Long> {

  List<ChapterUserWord> findByChapterId(Long chapterId);

  List<ChapterUserWord> findByUserWordId(Long userWordId);

  void deleteByChapterIdAndUserWordId(Long chapterId, Long userWordId);
}
