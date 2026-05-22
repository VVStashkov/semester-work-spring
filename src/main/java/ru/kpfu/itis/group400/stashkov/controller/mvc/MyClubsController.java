package ru.kpfu.itis.group400.stashkov.controller.mvc;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.kpfu.itis.group400.stashkov.dto.ClubDto;
import ru.kpfu.itis.group400.stashkov.service.ClubService;

@Controller
@RequiredArgsConstructor
public class MyClubsController {

    private final ClubService clubService;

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