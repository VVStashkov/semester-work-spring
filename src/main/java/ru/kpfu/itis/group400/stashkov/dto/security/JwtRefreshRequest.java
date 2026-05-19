package ru.kpfu.itis.group400.stashkov.dto.security;

import jakarta.validation.constraints.NotBlank;

public record JwtRefreshRequest(@NotBlank String token) {
}
