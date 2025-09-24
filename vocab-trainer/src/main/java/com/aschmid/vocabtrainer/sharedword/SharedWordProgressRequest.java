package com.aschmid.vocabtrainer.sharedword;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

public record SharedWordProgressRequest(
    Long id,
    @NotNull(message = "1401")
    Integer repetitions,
    @NotNull(message = "1402")
    Double easeFactor,
    @NotNull(message = "1403")
    Integer intervalDays,
    LocalDateTime nextReviewDue,
    LocalDateTime lastReviewed,
    @NotNull(message = "1404")
    Long sharedWordId,
    @NotNull(message = "1405")
    Long userId
) {
}
