package com.aschmid.vocabtrainer.deck.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record DeckUpdateRequestDto(
    @NotNull(message = "203")
    @NotEmpty(message = "203")
    @NotBlank(message = "203")
    String title,
    String description,
    @NotNull(message = "204")
    @NotEmpty(message = "204")
    @NotBlank(message = "204")
    String language,
    Boolean isShared
) {
}
