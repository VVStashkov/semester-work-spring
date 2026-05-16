package ru.kpfu.itis.group400.stashkov.service;

import ru.kpfu.itis.group400.stashkov.entity.Event;
import ru.kpfu.itis.group400.stashkov.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @Transactional(readOnly = true)
    public List<Event> findAll() {
        return eventRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Event> findById(Long id) {
        return eventRepository.findById(id);
    }

    @Transactional
    public Event create(Event event) {
        return eventRepository.save(event);
    }

    @Transactional
    public Optional<Event> update(Long id, Event updatedEvent) {
        return eventRepository.findById(id).map(existing -> {
            existing.setTitle(updatedEvent.getTitle());
            existing.setAddress(updatedEvent.getAddress());
            existing.setDateTime(updatedEvent.getDateTime());
            existing.setMaxParticipants(updatedEvent.getMaxParticipants());
            existing.setStatus(updatedEvent.getStatus());
            return existing;
        });
    }

    @Transactional
    public boolean delete(Long id) {
        if (!eventRepository.existsById(id)) return false;
        eventRepository.deleteById(id);
        return true;
    }
}