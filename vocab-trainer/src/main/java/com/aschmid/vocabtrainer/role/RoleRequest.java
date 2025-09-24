package com.aschmid.vocabtrainer.role;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

public record RoleRequest(
    Long id,
    @NotNull(message = "501")
    @NotEmpty(message = "501")
    @NotBlank(message = "501")
    String name
) {
}
