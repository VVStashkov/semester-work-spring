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
import ru.kpfu.itis.group400.stashkov.config.properties.PaginationProperties;
import ru.kpfu.itis.group400.stashkov.dto.ClubDto;
import ru.kpfu.itis.group400.stashkov.dto.CreateClubDto;
import ru.kpfu.itis.group400.stashkov.service.ClubService;
import ru.kpfu.itis.group400.stashkov.service.TopicService;

import java.util.List;

@RequestMapping("/clubs")
@Controller
@RequiredArgsConstructor
public class ClubController {

    private final ClubService clubService;
    private final TopicService topicService;
    private final PaginationProperties paginationProperties;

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

        if (currentUser != null) {
            boolean isMember = clubService.isMember(currentUser.getUsername(), id);
            model.addAttribute("isMember", isMember);
        } else {
            model.addAttribute("isMember", false);
        }
         model.addAttribute("topics", topicService.findTopicsByClubId(id, Pageable.ofSize(5)));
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

    @GetMapping("/my-clubs")
    public String myClubs(@AuthenticationPrincipal UserDetails currentUser,
                          @RequestParam(defaultValue = "0") int page,
                          @RequestParam(defaultValue = "10") int size,
                          Model model) {
        if (currentUser == null) {
            return "redirect:/login";
        }
        Pageable pageable = PageRequest.of(page, size);
        Page<ClubDto> clubs = clubService.findUserClubs(currentUser.getUsername(), pageable);
        model.addAttribute("clubs", clubs);
        return "my-clubs";
    }

}
