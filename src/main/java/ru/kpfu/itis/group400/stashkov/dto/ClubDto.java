package ru.kpfu.itis.group400.stashkov.dto;

import java.time.LocalDateTime;
import java.util.Set;

public record ClubDto(Long id,
                      String name,
                      String description,
                      LocalDateTime createdAt,
                      Set<String> tagNames) {
}
