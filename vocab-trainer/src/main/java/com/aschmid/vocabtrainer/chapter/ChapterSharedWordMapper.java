package com.aschmid.vocabtrainer.chapter;

import com.aschmid.vocabtrainer.sharedword.SharedWord;
import com.aschmid.vocabtrainer.sharedword.SharedWordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChapterSharedWordMapper {

  private final ChapterRepository chapterRepository;
  private final SharedWordRepository sharedWordRepository;

  public ChapterSharedWord toChapterSharedWord(ChapterSharedWordRequest request) {
    ChapterSharedWord.ChapterSharedWordBuilder builder = ChapterSharedWord.builder()
        .id(request.id());

    if (request.chapterId() != null) {
      Chapter chapter = chapterRepository.findById(request.chapterId())
          .orElseThrow(() -> new IllegalArgumentException("Chapter not found with id: " + request.chapterId()));
      builder.chapter(chapter);
    }

    if (request.sharedWordId() != null) {
      SharedWord sharedWord = sharedWordRepository.findById(request.sharedWordId())
          .orElseThrow(() -> new IllegalArgumentException("SharedWord not found with id: " + request.sharedWordId()));
      builder.sharedWord(sharedWord);
    }

    return builder.build();
  }
}
