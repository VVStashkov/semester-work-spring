package ru.kpfu.itis.group400.stashkov.service;

import ru.kpfu.itis.group400.stashkov.entity.Event;
import java.util.List;
import java.util.Optional;

public interface EventService {
    List<Event> findAll();
    Optional<Event> findById(Long id);
    Event create(Event event);
    Optional<Event> update(Long id, Event event);
    boolean delete(Long id);
}