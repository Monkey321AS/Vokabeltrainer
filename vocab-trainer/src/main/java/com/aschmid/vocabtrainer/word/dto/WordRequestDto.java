package com.aschmid.vocabtrainer.word.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record WordRequestDto(
    // Part of Word entity
    @NotNull(message = "1001")
    @NotEmpty(message = "1001")
    @NotBlank(message = "1001")
    String baseForm,
    String scriptForm,
    String transliteration,
    String partOfSpeech,
    String notes,
    // Part of translation
    @NotNull(message = "1002")
    @NotEmpty(message = "1002")
    @NotBlank(message = "1002")
    String translation,
    String context,
    // Deck association
    @NotNull(message = "1003")
    Long deckId,
    // Chapter association
    Long chapterId
) {
}
