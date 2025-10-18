package com.aschmid.vocabtrainer.chapter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record ChapterRequestDto(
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
