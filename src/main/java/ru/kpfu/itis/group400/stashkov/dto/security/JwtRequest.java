package ru.kpfu.itis.group400.stashkov.dto.security;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record JwtRequest(
        @NotBlank @Email String login,
        @NotBlank String password
) {}