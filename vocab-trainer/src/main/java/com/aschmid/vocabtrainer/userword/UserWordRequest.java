package com.aschmid.vocabtrainer.userword;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record UserWordRequest(
    Long id,
    @NotNull(message = "1001")
    @NotEmpty(message = "1001")
    @NotBlank(message = "1001")
    String baseForm,
    @NotNull(message = "1002")
    @NotEmpty(message = "1002")
    @NotBlank(message = "1002")
    String scriptForm,
    @NotNull(message = "1003")
    @NotEmpty(message = "1003")
    @NotBlank(message = "1003")
    String transliteration,
    String partOfSpeech,
    String notes
) {
}
