package ru.kpfu.itis.group400.stashkov.dto;

import java.time.LocalDateTime;
import java.util.List;

public record TopicDto(
        Long id,
        String title,
        String content,
        LocalDateTime createdAt,
        Long authorId,
        String authorName,
        Long clubId,
        List<String> imageUrls,
        Long commentCount
) {}