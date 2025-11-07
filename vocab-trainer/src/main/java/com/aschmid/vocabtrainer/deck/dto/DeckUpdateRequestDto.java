package com.aschmid.vocabtrainer.deck.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record DeckUpdateRequestDto(
    @NotNull(message = "201")
    @NotEmpty(message = "201")
    @NotBlank(message = "201")
    String title,
    String description,
    @NotNull(message = "202")
    @NotEmpty(message = "202")
    @NotBlank(message = "202")
    String language,
    Boolean isShared
) {
}

