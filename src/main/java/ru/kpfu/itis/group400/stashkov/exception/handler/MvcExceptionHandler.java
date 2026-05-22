package ru.kpfu.itis.group400.stashkov.exception.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import ru.kpfu.itis.group400.stashkov.exception.ClubNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.EventNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.EventStatusNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.MemberRoleNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.TopicNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.TopicServiceException;
import ru.kpfu.itis.group400.stashkov.exception.UserNotFoundException;

@Slf4j
@ControllerAdvice(basePackages = "ru/kpfu/itis/group400/stashkov/controller/mvc" )
public class MvcExceptionHandler {

    @ExceptionHandler({ClubNotFoundException.class, EventStatusNotFoundException.class, MemberRoleNotFoundException.class,
                        TopicNotFoundException.class, UserNotFoundException.class, EventNotFoundException.class, BadCredentialsException.class})
    public ModelAndView handleNotFound(Exception ex) {
        log.error("Client error: {}", ex.getMessage(), ex);
        ModelAndView mav = new ModelAndView("error");
        mav.setStatus(HttpStatus.NOT_FOUND);
        mav.addObject("status", 404);
        mav.addObject("error", "Resource not found");
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    @ExceptionHandler({Exception.class, TopicServiceException.class})
    public ModelAndView handleGenericException(Exception ex) {
        log.error("Internal server error", ex);
        ModelAndView mav = new ModelAndView("error");
        mav.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        mav.addObject("status", 500);
        mav.addObject("error", "Internal server error");
        mav.addObject("message", "Please try again later.");
        return mav;
    }

    @ExceptionHandler(IllegalStateException.class)
    public ModelAndView handleIllegalState(IllegalStateException ex) {
        log.error("Bad request: {}", ex.getMessage(), ex);
        ModelAndView mav = new ModelAndView("error");
        mav.setStatus(HttpStatus.CONFLICT);
        mav.addObject("status", 409);
        mav.addObject("error", "Conflict");
        mav.addObject("message", ex.getMessage());
        return mav;
    }

}
