package com.aschmid.vocabtrainer.chapter;

import jakarta.validation.constraints.NotNull;

public record ChapterSharedWordRequest(
    Long id,
    @NotNull(message = "601")
    Long chapterId,
    @NotNull(message = "602")
    Long sharedWordId
) {
}
