package ru.kpfu.itis.group400.stashkov.exception;

public class EventStatusNotFoundException extends RuntimeException {
    public EventStatusNotFoundException(String message) {
        super(message);
    }
}
