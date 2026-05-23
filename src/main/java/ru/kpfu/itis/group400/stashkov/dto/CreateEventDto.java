package ru.kpfu.itis.group400.stashkov.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.kpfu.itis.group400.stashkov.entity.Event;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateEventDto {
  @NotNull private Long clubId;

  @NotBlank private String title;

  private String address;

  @NotNull @Future private LocalDateTime dateTime;

  private Integer maxParticipants;

  private Event.EventStatus status = Event.EventStatus.PLANNED;
}
