package com.aschmid.vocabtrainer.userword;

import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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
}
