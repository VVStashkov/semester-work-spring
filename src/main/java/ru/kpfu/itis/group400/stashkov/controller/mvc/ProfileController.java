package ru.kpfu.itis.group400.stashkov.controller.mvc;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ru.kpfu.itis.group400.stashkov.service.UserService;

import java.time.format.DateTimeFormatter;

@Controller
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal UserDetails currentUser, Model model) {
        if (currentUser == null) return "redirect:/login";
        var user = userService.findByEmail(currentUser.getUsername());
        model.addAttribute("user", user);
        model.addAttribute("formattedRegisteredAt", user.getRegisteredAt().format(dateFormatter));
        return "profile";
    }
}