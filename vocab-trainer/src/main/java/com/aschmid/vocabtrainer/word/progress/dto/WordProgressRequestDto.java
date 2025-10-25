package com.aschmid.vocabtrainer.word.progress.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record WordProgressRequestDto(
    Long id,
    @NotNull(message = "1301")
    Integer repetitions,
    @NotNull(message = "1302")
    Double easeFactor,
    @NotNull(message = "1303")
    Integer intervalDays,
    LocalDateTime nextReviewDue,
    LocalDateTime lastReviewed,
    @NotNull(message = "1304")
    Long wordId,
    @NotNull(message = "1305")
    String userId
) {
}
