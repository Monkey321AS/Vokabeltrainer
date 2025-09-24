package com.aschmid.vocabtrainer.chapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChapterService {

  private final ChapterRepository chapterRepository;
  private final ChapterMapper chapterMapper;
  private final ChapterSharedWordRepository chapterSharedWordRepository;
  private final ChapterSharedWordMapper chapterSharedWordMapper;
  private final ChapterUserWordRepository chapterUserWordRepository;
  private final ChapterUserWordMapper chapterUserWordMapper;

  public Long save(ChapterRequest request) {
    Chapter chapter = chapterMapper.toChapter(request);
    return chapterRepository.save(chapter).getId();
  }

  public Long addSharedWord(ChapterSharedWordRequest request) {
    ChapterSharedWord chapterSharedWord = chapterSharedWordMapper.toChapterSharedWord(request);
    return chapterSharedWordRepository.save(chapterSharedWord).getId();
  }

  public Long addUserWord(ChapterUserWordRequest request) {
    ChapterUserWord chapterUserWord = chapterUserWordMapper.toChapterUserWord(request);
    return chapterUserWordRepository.save(chapterUserWord).getId();
  }
}
