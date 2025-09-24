package com.aschmid.vocabtrainer.deck;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record DeckRequest(
    Long id,
    @NotNull(message = "201")
    @NotEmpty(message = "201")
    @NotBlank(message = "201")
    String title,
    String description,
    Boolean isShared
) {
}
