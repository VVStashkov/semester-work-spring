package ru.kpfu.itis.group400.stashkov.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;

public record CreateTopicDto(
    @NotBlank String title, @NotBlank String content, List<MultipartFile> images) {
  public CreateTopicDto() {
    this(null, null, null);
  }
}
