package com.aschmid.vocabtrainer.word.form.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record WordFormRequestDto(
    Long id,
    @NotNull(message = "901")
    @NotEmpty(message = "901")
    @NotBlank(message = "901")
    String form,
    @NotNull(message = "902")
    @NotEmpty(message = "902")
    @NotBlank(message = "902")
    String formType,
    @NotNull(message = "903")
    Long wordId
) {
}
