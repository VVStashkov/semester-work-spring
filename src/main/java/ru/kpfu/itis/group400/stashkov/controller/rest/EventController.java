package ru.kpfu.itis.group400.stashkov.controller.rest;

import ru.kpfu.itis.group400.stashkov.api.generated.api.EventApi;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.CreateEventRequestDto;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.EventDto;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.UpdateEventRequestDto;
import ru.kpfu.itis.group400.stashkov.service.EventService;
import ru.kpfu.itis.group400.stashkov.service.mapper.EventMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@RestController
public class EventController implements EventApi {

    private final EventService eventService;
    private final EventMapper eventWrapper;

    public EventController(EventService eventService, EventMapper eventWrapper) {
        this.eventService = eventService;
        this.eventWrapper = eventWrapper;
    }

    @Override
    public ResponseEntity<List<EventDto>> getAllEvents() {
        return ResponseEntity.ok(
                eventService.findAll().stream()
                        .map(eventWrapper::toDto)
                        .toList()
        );
    }

    @Override
    public ResponseEntity<EventDto> getEventById(Long id) {
        return eventService.findById(id)
                .map(eventWrapper::toDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<EventDto> createEvent(CreateEventRequestDto request) {
        var entity = eventWrapper.toEntity(request);
        var saved = eventService.create(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(eventWrapper.toDto(saved));
    }

    @Override
    public ResponseEntity<EventDto> updateEvent(Long id, UpdateEventRequestDto request) {
        return eventService.findById(id)
                .map(existing -> {
                    eventWrapper.updateEntity(existing, request);
                    var updated = eventService.update(id, existing).orElseThrow();
                    return ResponseEntity.ok(eventWrapper.toDto(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Void> deleteEvent(Long id) {
        return eventService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }
}