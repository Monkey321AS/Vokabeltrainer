package com.aschmid.vocabtrainer.userword;

import com.aschmid.vocabtrainer.common.PageResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("userWords")
@RequiredArgsConstructor
@Tag(name = "UserWord")
public class UserWordController {
  private final UserWordService service;

  @PostMapping
  public ResponseEntity<Long> createUserWord(@Valid @RequestBody UserWordRequest request,
      Authentication connectedUser) {
    return ResponseEntity.ok(service.save(request, connectedUser));
  }

  @GetMapping("{userWord-id}")
  public ResponseEntity<UserWordResponse> getById(@PathVariable("userWord-id") Long id) {
    return ResponseEntity.ok(service.getById(id));
  }

  @GetMapping("/user")
  public ResponseEntity<PageResponse<UserWordResponse>> findAllUserWordsByUser(
      @RequestParam(name = "page", defaultValue = "0", required = false) int page,
      @RequestParam(name = "size", defaultValue = "10", required = false) int size,
      Authentication connectedUser) {
    return ResponseEntity.ok(service.findAllUserWordsByUser(page, size, connectedUser));
  }
}
