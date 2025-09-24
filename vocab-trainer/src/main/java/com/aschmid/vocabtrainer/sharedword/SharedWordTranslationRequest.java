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
    @NotNull(message = "1202")
    @NotEmpty(message = "1202")
    @NotBlank(message = "1202")
    String language,
    String context,
    @NotNull(message = "1203")
    Long sharedWordId
) {
}
