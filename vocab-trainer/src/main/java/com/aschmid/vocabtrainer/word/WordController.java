package com.aschmid.vocabtrainer.word;

import com.aschmid.vocabtrainer.common.PageResponse;
import com.aschmid.vocabtrainer.word.dto.WordRequestDto;
import com.aschmid.vocabtrainer.word.dto.WordResponseDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("words")
@RequiredArgsConstructor
@Tag(name = "Word")
public class WordController {
  private final WordService service;

  @PostMapping
  public ResponseEntity<Long> createWord(@Valid @RequestBody WordRequestDto request,
      Authentication connectedUser) {
    return ResponseEntity.ok(service.save(request, connectedUser));
  }

  @GetMapping("{word-id}")
  public ResponseEntity<WordResponseDto> getById(@PathVariable("word-id") Long id) {
    return ResponseEntity.ok(service.getById(id));
  }

  @GetMapping("/deck/{deck-id}")
  public ResponseEntity<PageResponse<WordResponseDto>> findAllWordsByDeck(
      @PathVariable("deck-id") Long deckId,
      @RequestParam(name = "page", defaultValue = "0", required = false) int page,
      @RequestParam(name = "size", defaultValue = "10", required = false) int size) {
    return ResponseEntity.ok(service.findAllWordsByDeck(page, size, deckId));
  }
}
