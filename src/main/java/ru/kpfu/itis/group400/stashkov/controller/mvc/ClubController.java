package ru.kpfu.itis.group400.stashkov.controller.mvc;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.EventDto;
import ru.kpfu.itis.group400.stashkov.config.properties.PaginationProperties;
import ru.kpfu.itis.group400.stashkov.dto.ClubDto;
import ru.kpfu.itis.group400.stashkov.dto.CreateClubDto;
import ru.kpfu.itis.group400.stashkov.service.ClubService;
import ru.kpfu.itis.group400.stashkov.service.EventService;
import ru.kpfu.itis.group400.stashkov.service.TopicService;

import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RequestMapping("/clubs")
@Controller
@RequiredArgsConstructor
public class ClubController {

    private final ClubService clubService;
    private final TopicService topicService;
    private final EventService eventService;

    private final PaginationProperties paginationProperties;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    @GetMapping
    public String listClubs(@RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "10") int size,
                            @RequestParam(required = false) String name,
                            @RequestParam(required = false) List<String> tags,
                            Model model) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ClubDto> clubs = clubService.searchClubByNameAndTags(name, tags, pageable);
        model.addAttribute("clubs", clubs);
        model.addAttribute("name", name);
        model.addAttribute("tags", tags);
        model.addAttribute("allTags", clubService.getAllTagNames(pageable));
        return "clubs";
    }

    @GetMapping("/{id}")
    public String clubDetails(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails currentUser,
                              Model model) {
        ClubDto club = clubService.findClubById(id);
        model.addAttribute("club", club);
        model.addAttribute("formattedCreatedAt", club.createdAt().format(dateFormatter));
        if (currentUser != null) {
            model.addAttribute("isMember", clubService.isMember(currentUser.getUsername(), id));
            model.addAttribute("canManageClub", clubService.canUserManageClub(id, currentUser.getUsername()));
        } else {
            model.addAttribute("isMember", false);
            model.addAttribute("canManageClub", false);
        }
        model.addAttribute("topics", topicService.findShortTopicsByClubId(id, 0, 5));

        Page<EventDto> eventsPage = eventService.findEventDtoByClubId(id, 0, 5);
        List<Map<String, Object>> events = eventsPage.getContent().stream().map(e -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", e.getId());
            map.put("title", e.getTitle());
            map.put("address", e.getAddress());
            map.put("status", e.getStatus().toString());
            map.put("formattedDateTime", e.getDateTime().format(dateTimeFormatter));
            return map;
        }).collect(Collectors.toList());
        model.addAttribute("events", events);
        model.addAttribute("eventsPage", eventsPage);
        return "club-details";
    }

    @GetMapping("/create")
    public String showCreateForm(@RequestParam(defaultValue = "0") int page,
                                 @RequestParam(defaultValue = "10") int size,
                                 Model model) {
        Pageable pageable = PageRequest.of(page, size);
        model.addAttribute("club", new CreateClubDto());
        model.addAttribute("allTags", clubService.getAllTagNames(pageable));
        return "create-club";
    }

    @PostMapping("/create")
    public String createClub(@Valid @ModelAttribute("club") CreateClubDto createClubDto,
                             BindingResult result,
                             @RequestParam(defaultValue = "0") int page,
                             @RequestParam(defaultValue = "10") int size,
                             @AuthenticationPrincipal UserDetails currentUser,
                             Model model) {
        if (currentUser == null) {
            return "redirect:/login";
        }
        if (result.hasErrors()) {
            Pageable pageable = PageRequest.of(page, size);
            model.addAttribute("allTags", clubService.getAllTagNames(pageable));
            return "create-club";
        }

        clubService.createClub(createClubDto, currentUser.getUsername());
        return "redirect:/clubs";
    }

    @PostMapping("/{id}/join")
    public String joinClub(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails currentUser) {
        if (currentUser == null) {
            return "redirect:/login";
        }
        clubService.joinClub(id, currentUser.getUsername());
        return "redirect:/clubs/" + id;
    }

    @PostMapping("/{id}/leave")
    public String leaveClub(@PathVariable Long id,
                            @AuthenticationPrincipal UserDetails currentUser) {
        if (currentUser == null) {
            return "redirect:/login";
        }
        clubService.leaveClub(id, currentUser.getUsername());
        return "redirect:/clubs/" + id;
    }

}
