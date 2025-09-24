package com.aschmid.vocabtrainer.sharedword;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record SharedWordRequest(
    Long id,
    @NotNull(message = "301")
    @NotEmpty(message = "301")
    @NotBlank(message = "301")
    String baseForm,
    @NotNull(message = "302")
    @NotEmpty(message = "302")
    @NotBlank(message = "302")
    String scriptForm,
    @NotNull(message = "303")
    @NotEmpty(message = "303")
    @NotBlank(message = "303")
    String transliteration,
    String partOfSpeech,
    String notes,
    @NotNull(message = "304")
    Long deckId
) {
}
