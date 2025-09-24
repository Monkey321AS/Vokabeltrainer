package com.aschmid.vocabtrainer.chapter;

import jakarta.validation.constraints.NotNull;

public record ChapterUserWordRequest(
    Long id,
    @NotNull(message = "701")
    Long chapterId,
    @NotNull(message = "702")
    Long userWordId
) {
}
