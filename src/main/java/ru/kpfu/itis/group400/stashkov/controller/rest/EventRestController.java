package ru.kpfu.itis.group400.stashkov.controller.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.EventDto;
import ru.kpfu.itis.group400.stashkov.service.EventService;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventRestController {

    private final EventService eventService;

    @GetMapping("/club/{clubId}")
    public ResponseEntity<Page<EventDto>> getEventsByClub(
            @PathVariable Long clubId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails currentUser) {
        Page<EventDto> events = eventService.findEventDtoByClubId(clubId, page, size);
        return ResponseEntity.ok(events);
    }

    @GetMapping("/all")
    public ResponseEntity<Page<EventDto>> getAllEventsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @AuthenticationPrincipal UserDetails currentUser) {
        Page<EventDto> events = eventService.findAllEventDto(page, size, currentUser != null ? currentUser.getUsername() : null);
        return ResponseEntity.ok(events);
    }
}