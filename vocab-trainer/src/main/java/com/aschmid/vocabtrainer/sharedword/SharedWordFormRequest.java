package com.aschmid.vocabtrainer.sharedword;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record SharedWordFormRequest(
    Long id,
    @NotNull(message = "1101")
    @NotEmpty(message = "1101")
    @NotBlank(message = "1101")
    String form,
    @NotNull(message = "1102")
    @NotEmpty(message = "1102")
    @NotBlank(message = "1102")
    String formType,
    @NotNull(message = "1103")
    Long sharedWordId
) {
}
