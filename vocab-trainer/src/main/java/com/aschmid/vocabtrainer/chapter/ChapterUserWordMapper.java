package com.aschmid.vocabtrainer.chapter;

import com.aschmid.vocabtrainer.userword.UserWord;
import com.aschmid.vocabtrainer.userword.UserWordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChapterUserWordMapper {

  private final ChapterRepository chapterRepository;
  private final UserWordRepository userWordRepository;

  public ChapterUserWord toChapterUserWord(ChapterUserWordRequest request) {
    ChapterUserWord.ChapterUserWordBuilder builder = ChapterUserWord.builder()
        .id(request.id());

    if (request.chapterId() != null) {
      Chapter chapter = chapterRepository.findById(request.chapterId())
          .orElseThrow(() -> new IllegalArgumentException("Chapter not found with id: " + request.chapterId()));
      builder.chapter(chapter);
    }

    if (request.userWordId() != null) {
      UserWord userWord = userWordRepository.findById(request.userWordId())
          .orElseThrow(() -> new IllegalArgumentException("UserWord not found with id: " + request.userWordId()));
      builder.userWord(userWord);
    }

    return builder.build();
  }
}
