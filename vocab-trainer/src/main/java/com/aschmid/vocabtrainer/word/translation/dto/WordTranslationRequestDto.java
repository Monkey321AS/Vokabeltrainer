package com.aschmid.vocabtrainer.word.translation.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record WordTranslationRequestDto(
    Long id,
    @NotNull(message = "1001")
    @NotEmpty(message = "1001")
    @NotBlank(message = "1001")
    String translation,
    String context,
    @NotNull(message = "1003")
    Long wordId
) {
}
