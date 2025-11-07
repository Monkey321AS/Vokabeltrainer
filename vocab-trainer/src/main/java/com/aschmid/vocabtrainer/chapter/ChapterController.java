package com.aschmid.vocabtrainer.chapter;

import com.aschmid.vocabtrainer.chapter.dto.ChapterRequestDto;
import com.aschmid.vocabtrainer.chapter.dto.ChapterResponseDto;
import com.aschmid.vocabtrainer.chapter.dto.ChapterUpdateRequestDto;
import com.aschmid.vocabtrainer.chapter.word.dto.ChapterWordRequestDto;
import com.aschmid.vocabtrainer.common.PageResponse;
import com.aschmid.vocabtrainer.exceptionHandler.ExceptionResponse;
import com.aschmid.vocabtrainer.word.dto.WordResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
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
@RequestMapping("chapter")
@RequiredArgsConstructor
@Tag(name = "Chapter")
public class ChapterController {

  private final ChapterService service;

  @Operation(summary = "Create a new chapter")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Chapter successfully created",
          content = @Content(schema = @Schema(implementation = Long.class))),
      @ApiResponse(responseCode = "400", description = """
          Invalid input data. Possible validation errors:
          - 101: title is required and must not be blank
          - 102: orderIndex is required
          - 103: deckId is required""",
          content = @Content(
              schema = @Schema(implementation = ExceptionResponse.class),
              examples = @ExampleObject(value = "{\"validationErrors\": [\"101\", \"103\"]}"))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "403", description = "No permission to create chapters",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @PostMapping
  public ResponseEntity<Long> createChapter(@Valid @RequestBody ChapterRequestDto request,
      Authentication authentication) {
    return ResponseEntity.ok(service.save(request, authentication));
  }

  @Operation(summary = "Get a chapter by ID")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Chapter successfully retrieved",
          content = @Content(schema = @Schema(implementation = ChapterResponseDto.class))),
      @ApiResponse(responseCode = "400", description = "Invalid ID",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Chapter not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("{chapter-id}")
  public ResponseEntity<ChapterResponseDto> getById(@PathVariable("chapter-id") Long id,
      Authentication authentication) {
    return ResponseEntity.ok(service.getById(id, authentication));
  }

  @Operation(summary = "Find all chapters with pagination")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Chapters successfully retrieved",
          content = @Content(schema = @Schema(implementation = PageResponse.class))),
      @ApiResponse(responseCode = "400", description = "Invalid parameters (page or size)",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping
  public ResponseEntity<PageResponse<ChapterResponseDto>> findAllChapters(
      @RequestParam(name = "page", defaultValue = "0", required = false) int page,
      @RequestParam(name = "size", defaultValue = "10", required = false) int size) {
    return ResponseEntity.ok(service.findAllChapters(page, size));
  }

  @Operation(summary = "Find all chapters of a specific deck")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Chapters successfully retrieved",
          content = @Content(schema = @Schema(implementation = List.class))),
      @ApiResponse(responseCode = "400", description = "Invalid deck ID",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Deck not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/deck/{deck-id}")
  public ResponseEntity<List<ChapterResponseDto>> findChaptersByDeck(@PathVariable("deck-id") Long deckId,
      Authentication authentication) {
    return ResponseEntity.ok(service.findChaptersByDeck(deckId, authentication));
  }

  @Operation(summary = "Add a word to a chapter")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Word successfully added to chapter",
          content = @Content(schema = @Schema(implementation = Long.class))),
      @ApiResponse(responseCode = "400", description = """
          Invalid input data. Possible validation errors:
          - 701: chapterId is required
          - 702: wordId is required""",
          content = @Content(
              schema = @Schema(implementation = ExceptionResponse.class),
              examples = @ExampleObject(value = "{\"validationErrors\": [\"701\"]}"))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "403", description = "No permission to add words",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Chapter or word not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @PostMapping("/word")
  public ResponseEntity<Long> addWordToChapter(@Valid @RequestBody ChapterWordRequestDto request,
      Authentication authentication) {
    return ResponseEntity.ok(service.addWord(request, authentication));
  }

  @Operation(summary = "Remove a word from a chapter")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Word successfully removed from chapter",
          content = @Content(schema = @Schema(implementation = Void.class))),
      @ApiResponse(responseCode = "400", description = "Invalid chapter or word ID",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "403", description = "No permission to remove words",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Chapter or word not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @DeleteMapping("/{chapter-id}/word/{word-id}")
  public ResponseEntity<Void> removeWordFromChapter(@PathVariable("chapter-id") Long chapterId,
      @PathVariable("word-id") Long wordId,
      Authentication authentication) {
    service.removeWord(chapterId, wordId, authentication);
    return ResponseEntity.ok().build();
  }

  @Operation(summary = "Get all words of a chapter")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Words successfully retrieved",
          content = @Content(schema = @Schema(implementation = List.class))),
      @ApiResponse(responseCode = "400", description = "Invalid chapter ID",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Chapter not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/{chapter-id}/words")
  public ResponseEntity<List<WordResponseDto>> getWordsByChapter(@PathVariable("chapter-id") Long chapterId,
      Authentication authentication) {
    return ResponseEntity.ok(service.getWordsByChapter(chapterId, authentication));
  }

  @Operation(summary = "Get all chapters that contain a specific word")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Chapters successfully retrieved",
          content = @Content(schema = @Schema(implementation = List.class))),
      @ApiResponse(responseCode = "400", description = "Invalid word ID",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Word not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/word/{word-id}")
  public ResponseEntity<List<ChapterResponseDto>> getChaptersByWord(@PathVariable("word-id") Long wordId,
      Authentication authentication) {
    return ResponseEntity.ok(service.getChaptersByWord(wordId, authentication));
  }

  @Operation(summary = "Update a chapter")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Chapter successfully updated",
          content = @Content(schema = @Schema(implementation = Void.class))),
      @ApiResponse(responseCode = "400", description = """
          Invalid input data. Possible validation errors:
          - 104: title is required and must not be blank
          - 105: orderIndex is required""",
          content = @Content(
              schema = @Schema(implementation = ExceptionResponse.class),
              examples = @ExampleObject(value = "{\"validationErrors\": [\"104\", \"105\"]}"))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "403", description = "No permission to update chapters",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Chapter not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @PutMapping("{chapter-id}")
  public ResponseEntity<Void> updateChapter(@PathVariable("chapter-id") Long id,
      @Valid @RequestBody ChapterUpdateRequestDto request,
      Authentication authentication) {
    service.update(id, request, authentication);
    return ResponseEntity.ok().build();
  }

  @Operation(summary = "Delete a chapter")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Chapter successfully deleted",
          content = @Content(schema = @Schema(implementation = Void.class))),
      @ApiResponse(responseCode = "400", description = "Invalid ID",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "403",
          description = "No permission to delete this chapter. Only owners and editors can delete chapters.",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Chapter not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @DeleteMapping("{chapter-id}")
  public ResponseEntity<Void> deleteChapter(@PathVariable("chapter-id") Long id, Authentication authentication) {
    service.delete(id, authentication);
    return ResponseEntity.ok().build();
  }

  @Operation(summary = "Delete a chapter including all its words")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Chapter and all its words successfully deleted",
          content = @Content(schema = @Schema(implementation = Void.class))),
      @ApiResponse(responseCode = "400", description = "Invalid ID",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "403",
          description = "No permission to delete this chapter. Only owners and editors can delete chapters.",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Chapter not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @DeleteMapping("{chapter-id}/with-words")
  public ResponseEntity<Void> deleteChapterWithWords(@PathVariable("chapter-id") Long id,
      Authentication authentication) {
    service.deleteWithWords(id, authentication);
    return ResponseEntity.ok().build();
  }
}
