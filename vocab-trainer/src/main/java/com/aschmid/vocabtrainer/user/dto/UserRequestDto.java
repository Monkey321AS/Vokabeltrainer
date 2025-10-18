package com.aschmid.vocabtrainer.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record UserRequestDto(
    Long id,
    @NotNull(message = "401")
    @NotEmpty(message = "401")
    @NotBlank(message = "401")
    String firstName,
    @NotNull(message = "402")
    @NotEmpty(message = "402")
    @NotBlank(message = "402")
    String lastName,
    @NotNull(message = "403")
    @NotEmpty(message = "403")
    @NotBlank(message = "403")
    String username,
    LocalDate dateOfBirth,
    @NotNull(message = "404")
    @NotEmpty(message = "404")
    @NotBlank(message = "404")
    @Email(message = "405")
    String email,
    @NotNull(message = "406")
    @NotEmpty(message = "406")
    @NotBlank(message = "406")
    String password,
    Boolean accountLocked,
    Boolean enabled
) {
}
