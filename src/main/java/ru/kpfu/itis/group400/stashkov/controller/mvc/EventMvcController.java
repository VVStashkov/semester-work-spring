package ru.kpfu.itis.group400.stashkov.controller.mvc;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.kpfu.itis.group400.stashkov.service.EventService;

import java.time.format.DateTimeFormatter;

@Controller
@RequiredArgsConstructor
public class EventMvcController {

    private final EventService eventService;
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @GetMapping("/events")
    public String listEvents(@RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             @AuthenticationPrincipal UserDetails currentUser,
                             Model model) {
        String email = currentUser != null ? currentUser.getUsername() : null;
        model.addAttribute("events", eventService.findAllEventDto(page, size, email));
        model.addAttribute("page", page);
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
        }
        return "event-details";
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