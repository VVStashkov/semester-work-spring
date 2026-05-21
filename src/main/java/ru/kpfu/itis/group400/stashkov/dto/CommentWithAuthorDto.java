package ru.kpfu.itis.group400.stashkov.dto;

import java.time.LocalDateTime;

public record CommentWithAuthorDto(
        Long id,
        String text,
        LocalDateTime createdAt,
        Long authorId,
        String authorName
) {}