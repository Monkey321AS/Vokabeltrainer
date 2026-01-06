package com.aschmid.vocabtrainer.word.progress;

import com.aschmid.vocabtrainer.exceptionHandler.ExceptionResponse;
import com.aschmid.vocabtrainer.word.progress.dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("word-progress")
@RequiredArgsConstructor
@Tag(name = "Word Progress")
public class WordProgressController {

  private final WordProgressService wordProgressService;

  @Operation(summary = "Get count of words due for review")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Count successfully retrieved",
          content = @Content(schema = @Schema(implementation = ReviewCountDto.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/due-count")
  public ResponseEntity<ReviewCountDto> getDueWordsCount(Authentication authentication) {
    return ResponseEntity.ok(wordProgressService.getDueWordsCount(authentication));
  }

  @Operation(summary = "Get available word counts for different learning modes in a deck")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Word counts successfully retrieved",
          content = @Content(schema = @Schema(implementation = AvailableWordsCountDto.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/deck/{deck-id}/available-count")
  public ResponseEntity<AvailableWordsCountDto> getAvailableWordsCount(
      @PathVariable("deck-id") Long deckId,
      Authentication authentication) {
    return ResponseEntity.ok(wordProgressService.getAvailableWordsCount(deckId, authentication));
  }

  @Operation(summary = "Get the next word due for review")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Review question successfully retrieved",
          content = @Content(schema = @Schema(implementation = ReviewQuestionDto.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "No words due for review",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/next-review")
  public ResponseEntity<ReviewQuestionDto> getNextReviewWord(Authentication authentication) {
    return ResponseEntity.ok(wordProgressService.getNextReviewWord(authentication));
  }

  @Operation(summary = "Submit and validate review answer")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Answer validated successfully",
          content = @Content(schema = @Schema(implementation = ReviewAnswerResponseDto.class))),
      @ApiResponse(responseCode = "400", description = """
          Invalid input data. Possible validation errors:
          - 1001: wordId is required
          - 1002: queryProperty is required
          - 1003: answers list is required and must not be empty""",
          content = @Content(
              schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Word or word progress not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @PostMapping("/submit-review")
  public ResponseEntity<ReviewAnswerResponseDto> submitReviewAnswer(
      @Valid @RequestBody ReviewAnswerRequestDto request,
      Authentication authentication) {
    return ResponseEntity.ok(wordProgressService.submitReviewAnswer(request, authentication));
  }

  @Operation(summary = "Get next new word from a deck (not yet reviewed)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "New word successfully retrieved",
          content = @Content(schema = @Schema(implementation = ReviewQuestionDto.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "No new words in this deck",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/deck/{deck-id}/new")
  public ResponseEntity<ReviewQuestionDto> getNextNewWordFromDeck(
      @PathVariable("deck-id") Long deckId,
      Authentication authentication) {
    return ResponseEntity.ok(wordProgressService.getNextNewWordFromDeck(deckId, authentication));
  }

  @Operation(summary = "Get next due word from a specific deck")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Due word successfully retrieved",
          content = @Content(schema = @Schema(implementation = ReviewQuestionDto.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "No words due for review in this deck",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/deck/{deck-id}/next-review")
  public ResponseEntity<ReviewQuestionDto> getNextDueWordFromDeck(
      @PathVariable("deck-id") Long deckId,
      Authentication authentication) {
    return ResponseEntity.ok(wordProgressService.getNextDueWordFromDeck(deckId, authentication));
  }

  @Operation(summary = "Get next due word from a specific chapter")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Due word successfully retrieved",
          content = @Content(schema = @Schema(implementation = ReviewQuestionDto.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "No words due for review in this chapter",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/chapter/{chapter-id}/next-review")
  public ResponseEntity<ReviewQuestionDto> getNextDueWordFromChapter(
      @PathVariable("chapter-id") Long chapterId,
      Authentication authentication) {
    return ResponseEntity.ok(wordProgressService.getNextDueWordFromChapter(chapterId, authentication));
  }

  @Operation(summary = "Get next word for practice from a deck (any word, regardless of review status)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Practice word successfully retrieved",
          content = @Content(schema = @Schema(implementation = ReviewQuestionDto.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "No words available for practice in this deck",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @PostMapping("/deck/{deck-id}/practice")
  public ResponseEntity<ReviewQuestionDto> getNextWordForPractice(
      @PathVariable("deck-id") Long deckId,
      @RequestBody(required = false) PracticeWordRequestDto request,
      Authentication authentication) {
    List<Long> excludeWordIds = request != null ? request.getExcludeWordIds() : null;
    return ResponseEntity.ok(wordProgressService.getNextWordForPractice(deckId, excludeWordIds, authentication));
  }

  @Operation(summary = "Submit practice answer (does not update intervals, only marks as reviewed)")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Practice answer validated successfully",
          content = @Content(schema = @Schema(implementation = ReviewAnswerResponseDto.class))),
      @ApiResponse(responseCode = "400", description = """
          Invalid input data. Possible validation errors:
          - 1001: wordId is required
          - 1002: queryProperty is required
          - 1003: answers list is required and must not be empty""",
          content = @Content(
              schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Word or word progress not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @PostMapping("/submit-practice")
  public ResponseEntity<ReviewAnswerResponseDto> submitPracticeAnswer(
      @Valid @RequestBody ReviewAnswerRequestDto request,
      Authentication authentication) {
    return ResponseEntity.ok(wordProgressService.submitPracticeAnswer(request, authentication));
  }
}

