package com.aschmid.vocabtrainer.deck.userpermission.dto;

import jakarta.validation.constraints.NotNull;

public record DeckUserPermissionRequestDto(
    Long id,
    @NotNull(message = "801")
    Long deckId,
    @NotNull(message = "802")
    Long userId,
    @NotNull(message = "803")
    String role
) {
}
