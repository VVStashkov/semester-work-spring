package ru.kpfu.itis.group400.stashkov.exception;

public class TopicServiceException extends RuntimeException {
    public TopicServiceException(String message, Exception cause) {
        super(message);
    }
}
