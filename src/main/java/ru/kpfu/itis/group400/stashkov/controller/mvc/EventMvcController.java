package ru.kpfu.itis.group400.stashkov.controller.mvc;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.EventDto;
import ru.kpfu.itis.group400.stashkov.dto.CreateEventDto;
import ru.kpfu.itis.group400.stashkov.dto.UpdateEventDto;
import ru.kpfu.itis.group400.stashkov.service.ClubService;
import ru.kpfu.itis.group400.stashkov.service.EventService;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequiredArgsConstructor
public class EventMvcController {

    private final EventService eventService;
    private final ClubService clubService;
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @GetMapping("/events")
    public String listEvents(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             @AuthenticationPrincipal UserDetails currentUser,
                             Model model) {
        String email = currentUser != null ? currentUser.getUsername() : null;
        Page<EventDto> eventsPage = eventService.findAllEventDto(page, size, email);
        List<Map<String, Object>> events = eventsPage.getContent().stream()
                .map(e -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("id", e.getId());
                    map.put("title", e.getTitle());
                    map.put("address", e.getAddress());
                    map.put("status", e.getStatus().name());
                    map.put("formattedDateTime", e.getDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
                    return map;
                })
                .collect(Collectors.toList());
        model.addAttribute("events", events);
        model.addAttribute("eventsPage", eventsPage);
        return "events";
    }

    @GetMapping("/events/{id}")
    public String eventDetails(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails currentUser,
                               Model model) {
        var event = eventService.findById(id).orElseThrow();
        model.addAttribute("event", event);
        model.addAttribute("formattedDateTime", event.getDateTime().format(dateTimeFormatter));

        if (currentUser != null) {
            boolean registered = eventService.isUserRegistered(id, currentUser.getUsername());
            model.addAttribute("registered", registered);
            boolean canEdit = eventService.canUserEditEvent(id, currentUser.getUsername());
            model.addAttribute("canEdit", canEdit);
        }
        return "event-details";
    }

    @GetMapping("/clubs/{clubId}/events/create")
    public String showCreateEventForm(@PathVariable Long clubId,
                                      @AuthenticationPrincipal UserDetails currentUser,
                                      Model model) {
        if (currentUser == null) {
            return "redirect:/login";
        }
        if (!clubService.canUserManageClub(clubId, currentUser.getUsername())) {
            return "redirect:/clubs/" + clubId + "?error=unauthorized";
        }
        model.addAttribute("clubId", clubId);
        model.addAttribute("event", new CreateEventDto());
        return "create-event";
    }

    @PostMapping("/clubs/{clubId}/events/create")
    public String createEventSubmit(@PathVariable Long clubId,
                                    @Valid @ModelAttribute("event") CreateEventDto createEventDto,
                                    BindingResult result,
                                    @AuthenticationPrincipal UserDetails currentUser,
                                    Model model) {
        log.info("Creating event for club {} by user {}", clubId, currentUser != null ? currentUser.getUsername() : "anonymous");
        if (currentUser == null) {
            return "redirect:/login";
        }
        if (result.hasErrors()) {
            log.warn("Validation errors: {}", result.getAllErrors());
            model.addAttribute("clubId", clubId);
            model.addAttribute("event", createEventDto);
            return "create-event";
        }
        try {
            eventService.createEvent(clubId, createEventDto, currentUser.getUsername());
            log.info("Event created successfully");
            return "redirect:/clubs/" + clubId;
        } catch (SecurityException e) {
            log.error("Security exception: {}", e.getMessage());
            return "redirect:/clubs/" + clubId + "?error=unauthorized";
        } catch (Exception e) {
            log.error("Error creating event", e);
            model.addAttribute("error", e.getMessage());
            model.addAttribute("clubId", clubId);
            model.addAttribute("event", createEventDto);
            return "create-event";
        }
    }

    @GetMapping("/events/{id}/edit")
    public String showEditEventForm(@PathVariable Long id,
                                    @AuthenticationPrincipal UserDetails currentUser,
                                    Model model) {
        if (currentUser == null) return "redirect:/login";
        var event = eventService.findById(id).orElseThrow();
        if (!eventService.canUserEditEvent(id, currentUser.getUsername())) {
            return "redirect:/events/" + id + "?error=unauthorized";
        }
        UpdateEventDto dto = new UpdateEventDto(
                event.getTitle(),
                event.getAddress(),
                event.getDateTime(),
                event.getMaxParticipants(),
                event.getStatus()
        );
        model.addAttribute("event", dto);
        model.addAttribute("eventId", id);
        model.addAttribute("formattedDateTime", event.getDateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")));
        return "edit-event";
    }

    @PostMapping("/events/{id}/edit")
    public String updateEventSubmit(@PathVariable Long id,
                                    @Valid @ModelAttribute("event") UpdateEventDto updateEventDto,
                                    BindingResult result,
                                    @AuthenticationPrincipal UserDetails currentUser,
                                    Model model) {
        if (currentUser == null) return "redirect:/login";
        if (result.hasErrors()) {
            model.addAttribute("eventId", id);
            model.addAttribute("event", updateEventDto);
            return "edit-event";
        }
        try {
            eventService.updateEvent(id, updateEventDto, currentUser.getUsername());
        } catch (SecurityException e) {
            return "redirect:/events/" + id + "?error=unauthorized";
        }
        return "redirect:/events/" + id;
    }

    @PostMapping("/events/{id}/delete")
    public String deleteEventSubmit(@PathVariable Long id,
                                    @AuthenticationPrincipal UserDetails currentUser) {
        if (currentUser == null) return "redirect:/login";
        Long clubId;
        try {
            clubId = eventService.deleteEvent(id, currentUser.getUsername());
        } catch (SecurityException e) {
            return "redirect:/events/" + id + "?error=unauthorized";
        }
        return "redirect:/clubs/" + clubId;
    }

    @PostMapping("/events/{id}/register")
    public String registerForEvent(@PathVariable Long id,
                                   @AuthenticationPrincipal UserDetails currentUser) {
        if (currentUser == null) return "redirect:/login";
        eventService.registerUser(id, currentUser.getUsername());
        return "redirect:/events/" + id;
    }

    @PostMapping("/events/{id}/cancel")
    public String cancelRegistration(@PathVariable Long id,
                                     @AuthenticationPrincipal UserDetails currentUser) {
        if (currentUser == null) return "redirect:/login";
        eventService.cancelRegistration(id, currentUser.getUsername());
        return "redirect:/events/" + id;
    }
}