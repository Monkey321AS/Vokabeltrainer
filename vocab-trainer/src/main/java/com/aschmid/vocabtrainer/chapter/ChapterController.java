package com.aschmid.vocabtrainer.chapter;

import com.aschmid.vocabtrainer.chapter.dto.ChapterRequestDto;
import com.aschmid.vocabtrainer.chapter.dto.ChapterResponseDto;
import com.aschmid.vocabtrainer.chapter.word.dto.ChapterWordRequestDto;
import com.aschmid.vocabtrainer.common.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("chapters")
@RequiredArgsConstructor
@Tag(name = "Chapter")
public class ChapterController {

  private final ChapterService service;

  @PostMapping
  public ResponseEntity<Long> createChapter(@Valid @RequestBody ChapterRequestDto request) {
    return ResponseEntity.ok(service.save(request));
  }

  @GetMapping("{chapter-id}")
  public ResponseEntity<ChapterResponseDto> getById(@PathVariable("chapter-id") Long id) {
    return ResponseEntity.ok(service.getById(id));
  }

  @GetMapping
  public ResponseEntity<PageResponse<ChapterResponseDto>> findAllChapters(
      @RequestParam(name = "page", defaultValue = "0", required = false) int page,
      @RequestParam(name = "size", defaultValue = "10", required = false) int size) {
    return ResponseEntity.ok(service.findAllChapters(page, size));
  }

  @GetMapping("/deck/{deck-id}")
  public ResponseEntity<List<ChapterResponseDto>> findChaptersByDeck(@PathVariable("deck-id") Long deckId) {
    return ResponseEntity.ok(service.findChaptersByDeck(deckId));
  }

  @PostMapping("/words")
  public ResponseEntity<Long> addWordToChapter(@Valid @RequestBody ChapterWordRequestDto request) {
    return ResponseEntity.ok(service.addWord(request));
  }
}

