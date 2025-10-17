package com.aschmid.vocabtrainer.userword;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record UserWordTranslationRequest(
    Long id,
    @NotNull(message = "1001")
    @NotEmpty(message = "1001")
    @NotBlank(message = "1001")
    String translation,
    String context,
    @NotNull(message = "1003")
    Long userWordId
) {
}
