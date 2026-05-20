package ru.kpfu.itis.group400.stashkov.dto;

import jakarta.validation.constraints.NotBlank;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public record CreateTopicDto(
        @NotBlank String title,
        @NotBlank String content,
        List<MultipartFile> images
) {
    public CreateTopicDto() {
        this(null, null, null);
    }
}