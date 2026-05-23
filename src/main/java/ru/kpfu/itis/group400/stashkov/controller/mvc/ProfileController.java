package ru.kpfu.itis.group400.stashkov.controller.mvc;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import ru.kpfu.itis.group400.stashkov.dto.UpdateUserNameDto;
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

    @GetMapping("/profile/edit")
    public String showEditProfileForm(@AuthenticationPrincipal UserDetails currentUser, Model model) {
        if (currentUser == null) return "redirect:/login";
        var user = userService.findByEmail(currentUser.getUsername());
        model.addAttribute("user", user);
        model.addAttribute("updateNameDto", new UpdateUserNameDto());
        return "edit-profile";
    }

    @PostMapping("/profile/update-name")
    public String updateName(@Valid @ModelAttribute("updateNameDto") UpdateUserNameDto dto,
                             BindingResult result,
                             @AuthenticationPrincipal UserDetails currentUser,
                             Model model) {
        if (currentUser == null) return "redirect:/login";
        if (result.hasErrors()) {
            var user = userService.findByEmail(currentUser.getUsername());
            model.addAttribute("user", user);
            return "edit-profile";
        }
        userService.updateUserName(currentUser.getUsername(), dto.getName());
        return "redirect:/profile?updated";
    }
}