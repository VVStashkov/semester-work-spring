package ru.kpfu.itis.group400.stashkov.dto;

import java.util.Set;

public record CreateClubDto(Long id,
                            String name,
                            String description,
                            Set<String> tagNames) {
}
