package ru.kpfu.itis.group400.stashkov.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.kpfu.itis.group400.stashkov.dto.CreateUserDto;
import ru.kpfu.itis.group400.stashkov.service.UserService;

@RestController
@RequiredArgsConstructor
public class VerificationController {

    private final UserService userService;

    @PostMapping("verification")
    public String verification(@RequestParam("code") String code, Model model) {
        boolean verified = userService.verifyUser(code);
        model.addAttribute("success", verified);

        if (verified) {
            model.addAttribute("message", "Email успешно подтверждён! Теперь вы можете войти.");
        } else {
            model.addAttribute("message", "Неверный или просроченный код подтверждения, попробуйте зарегистрироваться ещё раз.");
        }

        return "verification"; //TODO добавить страницу или изменить страницу login, чтобы там отображалось сообщение
    }

}
