package com.aschmid.vocabtrainer.chapter;

import com.aschmid.vocabtrainer.userword.Word;
import com.aschmid.vocabtrainer.userword.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChapterWordMapper {

  private final ChapterRepository chapterRepository;
  private final WordRepository wordRepository;

  public ChapterWord toChapterWord(ChapterWordRequest request) {
    ChapterWord.ChapterWordBuilder builder = ChapterWord.builder()
        .id(request.id());

    if (request.chapterId() != null) {
      Chapter chapter = chapterRepository.findById(request.chapterId())
          .orElseThrow(() -> new IllegalArgumentException("Chapter not found with id: " + request.chapterId()));
      builder.chapter(chapter);
    }

    if (request.wordId() != null) {
      Word word = wordRepository.findById(request.wordId())
          .orElseThrow(() -> new IllegalArgumentException("Word not found with id: " + request.wordId()));
      builder.word(word);
    }

    return builder.build();
  }
}
