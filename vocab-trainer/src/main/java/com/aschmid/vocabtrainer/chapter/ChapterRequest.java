package com.aschmid.vocabtrainer.chapter;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record ChapterRequest(
    Long id,
    @NotNull(message = "101")
    @NotEmpty(message = "101")
    @NotBlank(message = "101")
    String title,
    @NotNull(message = "102")
    Integer orderIndex,
    @NotNull(message = "103")
    Long deckId
) {
}
