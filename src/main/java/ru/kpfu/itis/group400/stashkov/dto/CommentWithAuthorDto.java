package ru.kpfu.itis.group400.stashkov.dto;

public record CommentWithAuthorDto(
        Long id,
        String text,
        java.time.LocalDateTime createdAt,
        Long authorId,
        String authorName
) {}