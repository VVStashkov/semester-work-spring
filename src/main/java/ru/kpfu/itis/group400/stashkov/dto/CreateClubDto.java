package ru.kpfu.itis.group400.stashkov.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.Set;

public record CreateClubDto(Long id,
                            @NotBlank String name,
                            String description,
                            String tagNames) {
    public CreateClubDto() {
        this(null, null, null, null);
    }
}