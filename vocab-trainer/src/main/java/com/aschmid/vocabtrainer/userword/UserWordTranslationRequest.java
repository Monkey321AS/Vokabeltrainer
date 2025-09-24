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
    @NotNull(message = "1002")
    @NotEmpty(message = "1002")
    @NotBlank(message = "1002")
    String language,
    String context,
    @NotNull(message = "1003")
    Long userWordId
) {
}
