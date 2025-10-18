package com.aschmid.vocabtrainer.chapter.word.dto;

import jakarta.validation.constraints.NotNull;

public record ChapterWordRequestDto(
    Long id,
    @NotNull(message = "701")
    Long chapterId,
    @NotNull(message = "702")
    Long wordId
) {
}
