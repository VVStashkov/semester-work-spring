package ru.kpfu.itis.group400.stashkov.controller.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RestController;
import ru.kpfu.itis.group400.stashkov.api.generated.api.EventApi;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.CreateEventRequestDto;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.EventDto;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.PageEventDto;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.UpdateEventRequestDto;
import ru.kpfu.itis.group400.stashkov.service.EventService;
import ru.kpfu.itis.group400.stashkov.service.mapper.EventMapper;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class EventApiController implements EventApi {

    private final EventService eventService;
    private final EventMapper eventMapper;

    @Override
    public ResponseEntity<List<EventDto>> getAllEvents() {
        return ResponseEntity.ok(
                eventService.findAll().stream()
                        .map(eventMapper::toDto)
                        .toList()
        );
    }

    @Override
    public ResponseEntity<EventDto> getEventById(Long id) {
        return eventService.findById(id)
                .map(eventMapper::toDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<EventDto> createEvent(CreateEventRequestDto request) {
        var entity = eventMapper.toEntity(request);
        var saved = eventService.create(entity);
        return ResponseEntity.status(HttpStatus.CREATED).body(eventMapper.toDto(saved));
    }

    @Override
    public ResponseEntity<EventDto> updateEvent(Long id, UpdateEventRequestDto request) {
        return eventService.findById(id)
                .map(existing -> {
                    eventMapper.updateEntity(existing, request);
                    var updated = eventService.update(id, existing).orElseThrow();
                    return ResponseEntity.ok(eventMapper.toDto(updated));
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @Override
    public ResponseEntity<Void> deleteEvent(Long id) {
        return eventService.delete(id)
                ? ResponseEntity.noContent().build()
                : ResponseEntity.notFound().build();
    }

    @Override
    public ResponseEntity<PageEventDto> getEventsByClub(Long clubId, Integer page, Integer size) {
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 10;
        String email = getCurrentUserEmail();
        Page<EventDto> eventPage = eventService.findEventDtoByClubId(clubId, pageNum, pageSize);
        return buildPageEventDtoResponse(eventPage);
    }

    @Override
    public ResponseEntity<PageEventDto> getMyRegisteredEvents(Integer page, Integer size) {
        String email = getCurrentUserEmail();
        if (email == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 10;
        Page<EventDto> eventPage = eventService.findRegisteredEventsByUser(email, pageNum, pageSize);
        return buildPageEventDtoResponse(eventPage);
    }

    private String getCurrentUserEmail() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getName())) {
            return auth.getName();
        }
        return null;
    }

    private ResponseEntity<PageEventDto> buildPageEventDtoResponse(Page<EventDto> page) {
        PageEventDto dto = new PageEventDto();
        dto.setContent(page.getContent());
        dto.setTotalPages(page.getTotalPages());
        dto.setTotalElements((int) page.getTotalElements());
        dto.setSize(page.getSize());
        dto.setNumber(page.getNumber());
        return ResponseEntity.ok(dto);
    }
}