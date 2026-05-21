package ru.kpfu.itis.group400.stashkov.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AddCommentRequest(
        @NotNull Long topicId,
        @NotBlank String text) {
}
