package ru.kpfu.itis.group400.stashkov.controller.mvc;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import ru.kpfu.itis.group400.stashkov.dto.ClubDto;
import ru.kpfu.itis.group400.stashkov.dto.CreateTopicDto;
import ru.kpfu.itis.group400.stashkov.dto.TopicDto;
import ru.kpfu.itis.group400.stashkov.service.ClubService;
import ru.kpfu.itis.group400.stashkov.service.TopicService;
import ru.kpfu.itis.group400.stashkov.service.UserService;

import java.time.format.DateTimeFormatter;
import java.util.List;

@Controller
@RequestMapping("/topics")
@RequiredArgsConstructor
public class TopicController {

    private final TopicService topicService;
    private final ClubService clubService;

    private final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @GetMapping("/clubs/{clubId}/create")
    public String showTopicCreateForm(@PathVariable Long clubId, Model model) {
        ClubDto club = clubService.findClubById(clubId);
        model.addAttribute("club", club);
        model.addAttribute("createTopicDto", new CreateTopicDto());
        return "create-topic";
    }

    @PostMapping("/clubs/{clubId}/create")
    public String createTopic(@PathVariable Long clubId,
                              @Valid @ModelAttribute("createTopicDto") CreateTopicDto createTopicDto,
                              BindingResult result,
                              @AuthenticationPrincipal UserDetails currentUser,
                              Model model) {
        if (currentUser == null) {
            return "redirect:/login";
        }
        if (result.hasErrors()) {
            ClubDto club = clubService.findClubById(clubId);
            model.addAttribute("club", club);
            return "create-topic";
        }

        topicService.createTopic(clubId, createTopicDto, currentUser.getUsername());

        return "redirect:/clubs/" + clubId;
    }

    @GetMapping("/{id}")
    public String topicDetails(@PathVariable Long id,
                               @AuthenticationPrincipal UserDetails currentUser,
                               Model model) {
        TopicDto topic = topicService.findTopicById(id);
        model.addAttribute("topic", topic);
        model.addAttribute("formattedCreatedAt", topic.createdAt().format(dateTimeFormatter));

        if (currentUser != null) {
            boolean canDelete = topicService.canDeleteTopic(id, currentUser.getUsername());
            model.addAttribute("canDelete", canDelete);
        } else {
            model.addAttribute("canDelete", false);
        }
        //todo give comments via AJAX

        return "topic-details";
    }

    @PostMapping("/{id}/delete")
    public String deleteTopic(@PathVariable Long id,
                              @AuthenticationPrincipal UserDetails currentUser) {
        if (currentUser == null) {
            return "redirect:/login";
        }

        Long clubId = topicService.findTopicById(id).clubId();
        topicService.deleteTopic(id, currentUser.getUsername());
        return "redirect:/clubs/" + clubId;
    }
}