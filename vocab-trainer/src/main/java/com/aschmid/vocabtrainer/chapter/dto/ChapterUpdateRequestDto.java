package com.aschmid.vocabtrainer.chapter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record ChapterUpdateRequestDto(
    @NotNull(message = "104")
    @NotEmpty(message = "104")
    @NotBlank(message = "104")
    String title,
    @NotNull(message = "105")
    Integer orderIndex
) {
}
