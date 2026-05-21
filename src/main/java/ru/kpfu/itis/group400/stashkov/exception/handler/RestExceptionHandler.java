package ru.kpfu.itis.group400.stashkov.exception.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.kpfu.itis.group400.stashkov.exception.ClubNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.EventStatusNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.MemberRoleNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.TopicNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.UserNotFoundException;

@Slf4j
@RestControllerAdvice(basePackages = "ru/kpfu/itis/group400/stashkov/controller/rest" )
public class RestExceptionHandler {

    @ExceptionHandler(ClubNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleClubNotFound(ClubNotFoundException ex) {
        log.error("Club not found: id={}", ex.id, ex);
        String message = String.format("club with id %d does not exist", ex.id);
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("Club not found", message));
    }

    @ExceptionHandler(EventStatusNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleEventStatusNotFound(EventStatusNotFoundException ex) {
        log.error(ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("incorrect event name", ex.getMessage()));
    }

    @ExceptionHandler(MemberRoleNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleMemberRoleNotFound(EventStatusNotFoundException ex) {
        log.error(ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("incorrect member name", ex.getMessage()));
    }

    @ExceptionHandler(TopicNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleTopicNotFound(TopicNotFoundException ex) {
        log.error(ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("incorrect topic id", ex.getMessage()));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleUserNotFound(UserNotFoundException ex) {
        log.error(ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse("incorrect topic id", ex.getMessage()));
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ErrorResponse> handleSecurityException(SecurityException ex) {
        log.error(ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ErrorResponse("Forbidden", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception ex) {
        log.error(ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("Internal Server Error", "An unexpected error occurred"));
    }

}
