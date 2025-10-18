package com.aschmid.vocabtrainer.role.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record RoleRequestDto(
    Long id,
    @NotNull(message = "501")
    @NotEmpty(message = "501")
    @NotBlank(message = "501")
    String name
) {
}
