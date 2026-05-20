package ru.kpfu.itis.group400.stashkov.dto;

import java.time.LocalDateTime;

public record ClubDto(Long id,
                      String name,
                      String description,
                      LocalDateTime createdAt) {
}
