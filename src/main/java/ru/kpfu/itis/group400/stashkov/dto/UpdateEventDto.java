package ru.kpfu.itis.group400.stashkov.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.kpfu.itis.group400.stashkov.entity.Event;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UpdateEventDto {
  @NotBlank private String title;

  private String address;

  @Future private LocalDateTime dateTime;

  private Integer maxParticipants;

  private Event.EventStatus status;
}
