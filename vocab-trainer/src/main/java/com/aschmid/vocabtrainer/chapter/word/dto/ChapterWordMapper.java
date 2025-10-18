package com.aschmid.vocabtrainer.chapter.word.dto;

import com.aschmid.vocabtrainer.chapter.Chapter;
import com.aschmid.vocabtrainer.chapter.ChapterRepository;
import com.aschmid.vocabtrainer.chapter.word.ChapterWord;
import com.aschmid.vocabtrainer.word.Word;
import com.aschmid.vocabtrainer.word.WordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ChapterWordMapper {

  private final ChapterRepository chapterRepository;
  private final WordRepository wordRepository;

  public ChapterWord toChapterWord(ChapterWordRequestDto request) {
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
