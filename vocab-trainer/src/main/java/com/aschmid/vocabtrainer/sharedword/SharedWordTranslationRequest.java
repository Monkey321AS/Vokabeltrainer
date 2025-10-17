package com.aschmid.vocabtrainer.sharedword;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record SharedWordTranslationRequest(
    Long id,
    @NotNull(message = "1201")
    @NotEmpty(message = "1201")
    @NotBlank(message = "1201")
    String translation,
    String context,
    @NotNull(message = "1203")
    Long sharedWordId
) {
}
