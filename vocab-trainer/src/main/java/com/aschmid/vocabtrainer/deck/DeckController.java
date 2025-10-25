package com.aschmid.vocabtrainer.deck;

import com.aschmid.vocabtrainer.common.PageResponse;
import com.aschmid.vocabtrainer.deck.dto.DeckRequestDto;
import com.aschmid.vocabtrainer.deck.dto.DeckResponseDto;
import com.aschmid.vocabtrainer.deck.userpermission.dto.DeckUserPermissionRequestDto;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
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

  @PostMapping
  public ResponseEntity<Long> createDeck(@Valid @RequestBody DeckRequestDto request,
      Authentication connectedUser) {
    return ResponseEntity.ok(service.save(request));
  }

  @GetMapping("{deck-id}")
  public ResponseEntity<DeckResponseDto> getById(@PathVariable("deck-id") Long id) {
    return ResponseEntity.ok(service.getById(id));
  }

  @GetMapping
  public ResponseEntity<PageResponse<DeckResponseDto>> findAllDecks(
      @RequestParam(name = "page", defaultValue = "0", required = false) int page,
      @RequestParam(name = "size", defaultValue = "10", required = false) int size) {
    return ResponseEntity.ok(service.findAllDecks(page, size));
  }

  @GetMapping("/user/{user-id}")
  public ResponseEntity<List<DeckResponseDto>> findDecksByUser(@PathVariable("user-id") String userId) {
    return ResponseEntity.ok(service.findDecksByUser(userId));
  }

  @GetMapping("/my-decks")
  public ResponseEntity<List<DeckResponseDto>> findMyDecks(Authentication authentication) {
    String userId = ((Jwt) authentication.getPrincipal()).getSubject();
    return ResponseEntity.ok(service.findDecksByUser(userId));
  }

  @GetMapping("/shared")
  public ResponseEntity<List<DeckResponseDto>> findSharedDecks() {
    return ResponseEntity.ok(service.findSharedDecks());
  }

  @GetMapping("/user/{user-id}/permissions")
  public ResponseEntity<List<DeckResponseDto>> findDecksWithUserPermission(@PathVariable("user-id") String userId) {
    return ResponseEntity.ok(service.findDecksWithUserPermission(userId));
  }

  @GetMapping("/my-permissions")
  public ResponseEntity<List<DeckResponseDto>> findMyDecksWithPermission(Authentication authentication) {
    String userId = ((Jwt) authentication.getPrincipal()).getSubject();
    return ResponseEntity.ok(service.findDecksWithUserPermission(userId));
  }

  @PostMapping("/permissions")
  public ResponseEntity<Long> addUserPermission(@Valid @RequestBody DeckUserPermissionRequestDto request) {
    return ResponseEntity.ok(service.addUserPermission(request));
  }
}
