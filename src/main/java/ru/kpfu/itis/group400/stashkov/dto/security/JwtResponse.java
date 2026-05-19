package ru.kpfu.itis.group400.stashkov.dto.security;

public record JwtResponse(
        String accessToken,
        String refreshToken
) {
}