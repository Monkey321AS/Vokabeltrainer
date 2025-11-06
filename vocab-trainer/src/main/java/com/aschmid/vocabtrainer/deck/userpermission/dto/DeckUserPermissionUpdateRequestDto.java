package com.aschmid.vocabtrainer.deck.userpermission.dto;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
public record DeckUserPermissionUpdateRequestDto(
    @NotNull(message = "801")
    Long deckId,
    @NotBlank(message = "804")
    @Email(message = "805")
    String email,
    @NotBlank(message = "803")
    String role
) {
}