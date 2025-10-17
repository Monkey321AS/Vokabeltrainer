package com.aschmid.vocabtrainer.chapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChapterService {

  private final ChapterRepository chapterRepository;
  private final ChapterMapper chapterMapper;
  private final ChapterWordRepository chapterWordRepository;
  private final ChapterWordMapper chapterWordMapper;

  public Long save(ChapterRequest request) {
    Chapter chapter = chapterMapper.toChapter(request);
    return chapterRepository.save(chapter).getId();
  }

  public Long addWord(ChapterWordRequest request) {
    ChapterWord chapterWord = chapterWordMapper.toChapterWord(request);
    return chapterWordRepository.save(chapterWord).getId();
  }
}
