package ru.kpfu.itis.group400.stashkov.service.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ru.kpfu.itis.group400.stashkov.entity.Event;
import ru.kpfu.itis.group400.stashkov.exception.EventStatusNotFoundException;

import java.util.Arrays;

@Component
public class StringToEventStatusConverter implements Converter<String, Event.EventStatus> {

    @Override
    public Event.EventStatus convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }
        try {
            return Event.EventStatus.valueOf(source);
        } catch (IllegalArgumentException e) {
            throw new EventStatusNotFoundException(
                    "Invalid event status: " + source +". Try any of " + Arrays.toString(Event.EventStatus.values()));
        }
    }
}
