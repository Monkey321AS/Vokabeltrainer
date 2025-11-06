package com.aschmid.vocabtrainer.word;

import com.aschmid.vocabtrainer.common.PageResponse;
import com.aschmid.vocabtrainer.exceptionHandler.ExceptionResponse;
import com.aschmid.vocabtrainer.word.dto.WordRequestDto;
import com.aschmid.vocabtrainer.word.dto.WordResponseDto;
import com.aschmid.vocabtrainer.word.dto.WordUpdateRequestDto;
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

@RestController
@RequestMapping("word")
@RequiredArgsConstructor
@Tag(name = "Word")
public class WordController {
  private final WordService service;

  @Operation(summary = "Create a new word")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Word successfully created",
          content = @Content(schema = @Schema(implementation = Long.class))),
      @ApiResponse(responseCode = "400", description = """
          Invalid input data. Possible validation errors:
          - 1001: baseForm is required and must not be blank
          - 1002: translations list is required and must not be empty
          - 1003: deckId is required""",
          content = @Content(
              schema = @Schema(implementation = ExceptionResponse.class),
              examples = @ExampleObject(value = "{\"validationErrors\": [\"1001\", \"1002\"]}"))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "403", description = "No permission to create words",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @PostMapping
  public ResponseEntity<Long> createWord(@Valid @RequestBody WordRequestDto request,
      Authentication connectedUser) {
    return ResponseEntity.ok(service.save(request, connectedUser));
  }

  @Operation(summary = "Get a word by ID")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Word successfully retrieved",
          content = @Content(schema = @Schema(implementation = WordResponseDto.class))),
      @ApiResponse(responseCode = "400", description = "Invalid ID",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Word not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("{word-id}")
  public ResponseEntity<WordResponseDto> getById(@PathVariable("word-id") Long id,
      Authentication authentication) {
    return ResponseEntity.ok(service.getById(id, authentication));
  }

  @Operation(summary = "Find all words of a deck with pagination")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Words successfully retrieved",
          content = @Content(schema = @Schema(implementation = PageResponse.class))),
      @ApiResponse(responseCode = "400", description = "Invalid parameters (page, size or deck-id)",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Deck not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/deck/{deck-id}")
  public ResponseEntity<PageResponse<WordResponseDto>> findAllWordsByDeck(
      @PathVariable("deck-id") Long deckId,
      @RequestParam(name = "page", defaultValue = "0", required = false) int page,
      @RequestParam(name = "size", defaultValue = "10", required = false) int size,
      Authentication authentication) {
    return ResponseEntity.ok(service.findAllWordsByDeck(page, size, deckId, authentication));
  }

  @Operation(summary = "Find all words of a deck that are not assigned to any chapter")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Unassigned words successfully retrieved",
          content = @Content(schema = @Schema(implementation = WordResponseDto.class))),
      @ApiResponse(responseCode = "400", description = "Invalid deck-id",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Deck not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/deck/{deck-id}/unassigned")
  public ResponseEntity<java.util.List<WordResponseDto>> findUnassignedWordsByDeck(
      @PathVariable("deck-id") Long deckId,
      Authentication authentication) {
    return ResponseEntity.ok(service.findUnassignedWordsByDeck(deckId, authentication));
  }

  @Operation(summary = "Update a word")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Word successfully updated",
          content = @Content(schema = @Schema(implementation = Void.class))),
      @ApiResponse(responseCode = "400", description = """
          Invalid input data. Possible validation errors:
          - 1004: baseForm is required and must not be blank
          - 1005: translations list is required and must not be empty""",
          content = @Content(
              schema = @Schema(implementation = ExceptionResponse.class),
              examples = @ExampleObject(value = "{\"validationErrors\": [\"1004\", \"1005\"]}"))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "403", description = "No permission to update words",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Word not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @PutMapping("{word-id}")
  public ResponseEntity<Void> updateWord(@PathVariable("word-id") Long id,
      @Valid @RequestBody WordUpdateRequestDto request,
      Authentication connectedUser) {
    service.update(id, request, connectedUser);
    return ResponseEntity.ok().build();
  }

  @Operation(summary = "Delete a word")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Word successfully deleted",
          content = @Content(schema = @Schema(implementation = Void.class))),
      @ApiResponse(responseCode = "400", description = "Invalid ID",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "403",
          description = "No permission to delete this word. Only owners and editors can delete words.",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Word not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @DeleteMapping("{word-id}")
  public ResponseEntity<Void> deleteWord(@PathVariable("word-id") Long id, Authentication authentication) {
    service.delete(id, authentication);
    return ResponseEntity.ok().build();
  }
}
