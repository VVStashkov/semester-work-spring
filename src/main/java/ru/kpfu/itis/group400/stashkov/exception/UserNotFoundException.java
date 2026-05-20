package ru.kpfu.itis.group400.stashkov.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(String message) {
        super(message);
    }
}
//todo добавить в GlobalExceptionHandler