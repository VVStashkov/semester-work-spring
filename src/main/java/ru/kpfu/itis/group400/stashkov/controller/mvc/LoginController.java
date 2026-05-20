package ru.kpfu.itis.group400.stashkov.controller.mvc;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.service.annotation.GetExchange;
import ru.kpfu.itis.group400.stashkov.dto.CreateUserDto;

@Controller
public class LoginController {

    @GetExchange("/login")
    public String login(@RequestBody CreateUserDto createUserDto) {
        return "login";
    }

}
