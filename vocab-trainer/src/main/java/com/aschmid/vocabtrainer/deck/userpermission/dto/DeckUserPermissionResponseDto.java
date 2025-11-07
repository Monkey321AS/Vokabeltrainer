package com.aschmid.vocabtrainer.deck.userpermission.dto;

import com.aschmid.vocabtrainer.deck.DeckRole;

public record DeckUserPermissionResponseDto(
    Long id,
    Long deckId,
    String userId,
    DeckRole role
) {
}

