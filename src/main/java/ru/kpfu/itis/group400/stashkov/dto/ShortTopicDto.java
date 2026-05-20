package ru.kpfu.itis.group400.stashkov.dto;

import java.time.LocalDateTime;

public record ShortTopicDto(Long id,
                            String title,
                            String content,
                            LocalDateTime createdAt,
                            Long clubId,
                            long commentCount) {
}
