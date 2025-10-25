package com.aschmid.vocabtrainer.word.translation;

import com.aschmid.vocabtrainer.word.translation.dto.WordTranslationResponseDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("translation")
@RequiredArgsConstructor
@Tag(name = "WordTranslation")
public class WordTranslationController {

  private final WordTranslationService wordTranslationService;

  @GetMapping("/word/{word-id}")
  public ResponseEntity<List<WordTranslationResponseDto>> getAllTranslationsByWordId(
      @PathVariable("word-id") Long wordId) {
    return ResponseEntity.ok(wordTranslationService.getAllTranslationsByWordId(wordId));
  }
}
