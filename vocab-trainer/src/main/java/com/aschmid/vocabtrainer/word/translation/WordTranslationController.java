package com.aschmid.vocabtrainer.word.translation;

import com.aschmid.vocabtrainer.exceptionHandler.ExceptionResponse;
import com.aschmid.vocabtrainer.word.translation.dto.WordTranslationResponseDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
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

  @Operation(summary = "Get all translations for a specific word")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Translations successfully retrieved",
          content = @Content(schema = @Schema(implementation = List.class))),
      @ApiResponse(responseCode = "400", description = "Invalid word ID",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Word not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/word/{word-id}")
  public ResponseEntity<List<WordTranslationResponseDto>> getAllTranslationsByWordId(
      @PathVariable("word-id") Long wordId) {
    return ResponseEntity.ok(wordTranslationService.getAllTranslationsByWordId(wordId));
  }
}
