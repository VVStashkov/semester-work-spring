package ru.kpfu.itis.group400.stashkov.exception;

import lombok.Getter;

@Getter
public class ClubNotFoundException extends RuntimeException {
    public Long id;
    public ClubNotFoundException(String message, Long id) {
        super();
        this.id = id;
    }
    public ClubNotFoundException(String message) {
        super(message);
    }
}
