package com.aschmid.vocabtrainer.deck;

import com.aschmid.vocabtrainer.common.PageResponse;
import com.aschmid.vocabtrainer.deck.dto.DeckRequestDto;
import com.aschmid.vocabtrainer.deck.dto.DeckResponseDto;
import com.aschmid.vocabtrainer.deck.dto.DeckUpdateRequestDto;
import com.aschmid.vocabtrainer.deck.userpermission.dto.DeckUserPermissionRequestDto;
import com.aschmid.vocabtrainer.deck.userpermission.dto.DeckUserPermissionUpdateRequestDto;
import com.aschmid.vocabtrainer.exceptionHandler.ExceptionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("deck")
@RequiredArgsConstructor
@Tag(name = "Deck")
public class DeckController {

  private final DeckService service;

  @Operation(summary = "Create a new deck")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Deck successfully created",
          content = @Content(schema = @Schema(implementation = Long.class))),
      @ApiResponse(responseCode = "400", description = """
          Invalid input data. Possible validation errors:
          - 201: title is required and must not be blank
          - 202: language is required and must not be blank""",
          content = @Content(
              schema = @Schema(implementation = ExceptionResponse.class),
              examples = @ExampleObject(value = "{\"validationErrors\": [\"201\"]}"))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "403", description = "No permission to create decks",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @PostMapping
  public ResponseEntity<Long> createDeck(@Valid @RequestBody DeckRequestDto request) {
    return ResponseEntity.ok(service.save(request));
  }

  @Operation(summary = "Get a deck by ID")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Deck successfully retrieved",
          content = @Content(schema = @Schema(implementation = DeckResponseDto.class))),
      @ApiResponse(responseCode = "400", description = "Invalid ID",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Deck not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("{deck-id}")
  public ResponseEntity<DeckResponseDto> getById(@PathVariable("deck-id") Long id) {
    return ResponseEntity.ok(service.getById(id));
  }

  @Operation(summary = "Update a deck")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Deck successfully updated"),
      @ApiResponse(responseCode = "400", description = """
          Invalid input data. Possible validation errors:
          - 201: title is required and must not be blank
          - 202: language is required and must not be blank""",
          content = @Content(
              schema = @Schema(implementation = ExceptionResponse.class),
              examples = @ExampleObject(value = "{\"validationErrors\": [\"201\", \"202\"]}"))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "403",
          description = "No permission to update this deck. Only owners and editors can update decks.",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Deck not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @PutMapping("{deck-id}")
  public ResponseEntity<Void> updateDeck(
      @PathVariable("deck-id") Long id,
      @Valid @RequestBody DeckUpdateRequestDto request,
      Authentication authentication) {
    service.update(id, request, authentication);
    return ResponseEntity.ok().build();
  }

  @Operation(summary = "Find all decks with pagination")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Decks successfully retrieved",
          content = @Content(schema = @Schema(implementation = PageResponse.class))),
      @ApiResponse(responseCode = "400", description = "Invalid parameters (page or size)",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping
  public ResponseEntity<PageResponse<DeckResponseDto>> findAllDecks(
      @RequestParam(name = "page", defaultValue = "0", required = false) int page,
      @RequestParam(name = "size", defaultValue = "10", required = false) int size) {
    return ResponseEntity.ok(service.findAllDecks(page, size));
  }

  @Operation(summary = "Find all decks of a specific user")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Decks successfully retrieved",
          content = @Content(schema = @Schema(implementation = List.class))),
      @ApiResponse(responseCode = "400", description = "Invalid user ID",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "User not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/user/{user-id}")
  public ResponseEntity<List<DeckResponseDto>> findDecksByUser(@PathVariable("user-id") String userId) {
    return ResponseEntity.ok(service.findDecksByUser(userId));
  }

  @Operation(summary = "Find all decks of the currently authenticated user")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Decks successfully retrieved",
          content = @Content(schema = @Schema(implementation = List.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/my-decks")
  public ResponseEntity<List<DeckResponseDto>> findMyDecks(Authentication authentication) {
    String userId = ((Jwt) authentication.getPrincipal()).getSubject();
    return ResponseEntity.ok(service.findDecksByUser(userId));
  }

  @Operation(summary = "Find paginated shared decks", description = "Returns shared decks with optional name filter")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Shared decks successfully retrieved",
          content = @Content(schema = @Schema(implementation = PageResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/shared")
  public ResponseEntity<PageResponse<DeckResponseDto>> findSharedDecks(
      @RequestParam(name = "page", defaultValue = "0") int page,
      @RequestParam(name = "size", defaultValue = "10") int size,
      @RequestParam(name = "search", required = false) String search) {
    return ResponseEntity.ok(service.findSharedDecks(page, size, search));
  }

  @Operation(summary = "Add a shared deck to the authenticated user")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Deck successfully added to user"),
      @ApiResponse(responseCode = "400", description = "Deck is not shared or invalid request",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Deck not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @PostMapping(value = "/{deck-id}/shared/join", produces = MediaType.APPLICATION_JSON_VALUE)
  public ResponseEntity<Void> joinSharedDeck(
      @PathVariable("deck-id") Long deckId,
      Authentication authentication) {
    service.addSharedDeckToCurrentUser(deckId, authentication);
    return ResponseEntity.ok().build();
  }

  @Operation(summary = "Find all decks for which a specific user has permissions")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Decks successfully retrieved",
          content = @Content(schema = @Schema(implementation = List.class))),
      @ApiResponse(responseCode = "400", description = "Invalid user ID",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "User not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/user/{user-id}/permissions")
  public ResponseEntity<List<DeckResponseDto>> findDecksWithUserPermission(@PathVariable("user-id") String userId) {
    return ResponseEntity.ok(service.findDecksWithUserPermission(userId));
  }

  @Operation(summary = "Find all decks for which the currently authenticated user has permissions")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Decks successfully retrieved",
          content = @Content(schema = @Schema(implementation = List.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping("/my-permissions")
  public ResponseEntity<List<DeckResponseDto>> findMyDecksWithPermission(Authentication authentication) {
    String userId = ((Jwt) authentication.getPrincipal()).getSubject();
    return ResponseEntity.ok(service.findDecksWithUserPermission(userId));
  }

  @Operation(summary = "Get current user's permission for a specific deck")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200",
          description = "Permission successfully retrieved (returns role: OWNER, EDITOR, VIEWER, or null)",
          content = @Content(schema = @Schema(implementation = String.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Deck not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @GetMapping(value = "/{deck-id}/my-permission", produces = "text/plain")
  public ResponseEntity<String> getMyPermissionForDeck(
      @PathVariable("deck-id") Long deckId,
      Authentication authentication) {
    DeckRole role = service.getUserPermissionForDeck(deckId, authentication);
    return ResponseEntity.ok(role != null ? role.name() : null);
  }

  @Operation(summary = "Add a user permission for a deck")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Permission successfully added",
          content = @Content(schema = @Schema(implementation = Long.class))),
      @ApiResponse(responseCode = "400", description = """
          Invalid input data. Possible validation errors:
          - 801: deckId is required
          - 802: userId is required
          - 803: role is required""",
          content = @Content(
              schema = @Schema(implementation = ExceptionResponse.class),
              examples = @ExampleObject(value = "{\"validationErrors\": [\"801\", \"802\"]}"))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "403", description = "No permission to add permissions",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Deck or user not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @PostMapping("/permissions")
  public ResponseEntity<Long> addUserPermission(@Valid @RequestBody DeckUserPermissionRequestDto request) {
    return ResponseEntity.ok(service.addUserPermission(request));
  }

  @Operation(summary = "Update or create a user permission for a deck using email")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Permission successfully updated/created",
          content = @Content(schema = @Schema(implementation = Void.class))),
      @ApiResponse(responseCode = "400", description = """
          Invalid input data. Possible validation errors:
          - 801: deckId is required
          - 803: role is required
          - 804: email is required
          - 805: email must be valid""",
          content = @Content(
              schema = @Schema(implementation = ExceptionResponse.class),
              examples = @ExampleObject(value = "{\"validationErrors\": [\"804\", \"805\"]}"))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "403", description = "Only the deck owner can update permissions",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Deck or user not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @PutMapping("/permissions")
  public ResponseEntity<Void> updateUserPermission(@Valid @RequestBody DeckUserPermissionUpdateRequestDto request,
      Authentication authentication) {
    service.updateUserPermission(request, authentication);
    return ResponseEntity.ok().build();
  }

  @Operation(summary = "Delete a deck")
  @ApiResponses(value = {
      @ApiResponse(responseCode = "200", description = "Deck successfully deleted",
          content = @Content(schema = @Schema(implementation = Void.class))),
      @ApiResponse(responseCode = "400", description = "Invalid ID",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "401", description = "Not authenticated",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "403",
          description = "No permission to delete this deck. Only owners and editors can delete decks.",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class))),
      @ApiResponse(responseCode = "404", description = "Deck not found",
          content = @Content(schema = @Schema(implementation = ExceptionResponse.class)))
  })
  @DeleteMapping("{deck-id}")
  public ResponseEntity<Void> deleteDeck(@PathVariable("deck-id") Long id, Authentication authentication) {
    service.delete(id, authentication);
    return ResponseEntity.ok().build();
  }
}
