package ru.kpfu.itis.group400.stashkov.service.mapper;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.CreateEventRequestDto;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.EventDto;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.UpdateEventRequestDto;
import ru.kpfu.itis.group400.stashkov.entity.Event;
import ru.kpfu.itis.group400.stashkov.exception.ClubNotFoundException;
import ru.kpfu.itis.group400.stashkov.repository.ClubRepository;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class EventMapper {

    private final ClubRepository clubRepository;

    public Event toEntity(CreateEventRequestDto request) {

        Long clubId = request.getClubId();

        if (!clubRepository.existsById(clubId)) {
            throw new ClubNotFoundException("club not found", clubId);
        }
        log.info("club for new event exists with id {}", clubId);
        Event event = new Event();
        event.setClub(clubRepository.getReferenceById(clubId));
        event.setTitle(request.getTitle());
        event.setAddress(request.getAddress());
        event.setDateTime(request.getDateTime());
        event.setMaxParticipants(request.getMaxParticipants());
        if (request.getStatus() != null) {
            event.setStatus(Event.EventStatus.valueOf(request.getStatus().name()));
        }
        return event;
    }

    public void updateEntity(Event event, UpdateEventRequestDto request) {
        if (request.getTitle() != null) event.setTitle(request.getTitle());
        if (request.getAddress() != null) event.setAddress(request.getAddress());
        if (request.getDateTime() != null) event.setDateTime(request.getDateTime());
        if (request.getMaxParticipants() != null) event.setMaxParticipants(request.getMaxParticipants());
        if (request.getStatus() != null) event.setStatus(Event.EventStatus.valueOf(request.getStatus().name()));
    }

    public EventDto toDto(Event event) {
        EventDto dto = new EventDto();
        dto.setId(event.getId());
        dto.setClubId(event.getClub().getId());
        dto.setTitle(event.getTitle());
        dto.setAddress(event.getAddress());
        dto.setDateTime(event.getDateTime());
        dto.setMaxParticipants(event.getMaxParticipants());
        dto.setStatus(EventDto.StatusEnum.valueOf(event.getStatus().name()));
        return dto;
    }
}