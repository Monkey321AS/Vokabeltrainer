package com.aschmid.vocabtrainer.word.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record WordUpdateRequestDto(
    @NotNull(message = "1004")
    @NotEmpty(message = "1004")
    @NotBlank(message = "1004")
    String baseForm,
    String scriptForm,
    String transliteration,
    String partOfSpeech,
    String notes,
    @NotNull(message = "1005")
    @NotEmpty(message = "1005")
    List<String> translations,
    String context
) {
}
