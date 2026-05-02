package ru.kpfu.itis.group400.stashkov.service;

import ru.kpfu.itis.group400.stashkov.api.generated.dto.CreateEventRequestDto;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.EventDto;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.UpdateEventRequestDto;
import ru.kpfu.itis.group400.stashkov.entity.Club;
import ru.kpfu.itis.group400.stashkov.entity.Event;
import ru.kpfu.itis.group400.stashkov.repository.ClubRepository;
import org.springframework.stereotype.Component;

@Component
public class EventWrapper {

    private final ClubRepository clubRepository;

    public EventWrapper(ClubRepository clubRepository) {
        this.clubRepository = clubRepository;
    }

    public Event toEntity(CreateEventRequestDto request) {
        Club club = clubRepository.findById(request.getClubId())
                .orElseThrow(() -> new RuntimeException("Club not found: " + request.getClubId()));
        Event event = new Event();
        event.setClub(club);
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