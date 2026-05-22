package ru.kpfu.itis.group400.stashkov.config;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(basePackages = "ru.kpfu.itis.group400.stashkov.controller.mvc")
public class GlobalModelAdvice {

    @ModelAttribute("currentUser")
    public UserDetails getCurrentUser(@AuthenticationPrincipal UserDetails currentUser) {
        return currentUser;
    }
}