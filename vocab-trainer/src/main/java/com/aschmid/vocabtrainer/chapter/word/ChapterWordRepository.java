package com.aschmid.vocabtrainer.chapter.word;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChapterWordRepository extends JpaRepository<ChapterWord, Long> {

  List<ChapterWord> findByChapterId(Long chapterId);

  List<ChapterWord> findByWordId(Long wordId);

  void deleteByChapterIdAndWordId(Long chapterId, Long wordId);

  void deleteByChapterId(Long chapterId);

  void deleteByWordId(Long wordId);
}
