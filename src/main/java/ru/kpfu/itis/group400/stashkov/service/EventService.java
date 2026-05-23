package ru.kpfu.itis.group400.stashkov.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.EventDto;
import ru.kpfu.itis.group400.stashkov.dto.CreateEventDto;
import ru.kpfu.itis.group400.stashkov.dto.UpdateEventDto;
import ru.kpfu.itis.group400.stashkov.entity.Club;
import ru.kpfu.itis.group400.stashkov.entity.ClubMember;
import ru.kpfu.itis.group400.stashkov.entity.Event;
import ru.kpfu.itis.group400.stashkov.entity.EventRegistration;
import ru.kpfu.itis.group400.stashkov.entity.User;
import ru.kpfu.itis.group400.stashkov.exception.ClubNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.EventNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.UserNotFoundException;
import ru.kpfu.itis.group400.stashkov.repository.ClubMemberRepository;
import ru.kpfu.itis.group400.stashkov.repository.ClubRepository;
import ru.kpfu.itis.group400.stashkov.repository.EventRegistrationRepository;
import ru.kpfu.itis.group400.stashkov.repository.EventRepository;
import ru.kpfu.itis.group400.stashkov.repository.UserRepository;
import ru.kpfu.itis.group400.stashkov.service.mapper.EventMapper;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class EventService {

    private final EventRepository eventRepository;
    private final EventRegistrationRepository eventRegistrationRepository;
    private final UserRepository userRepository;
    private final ClubRepository clubRepository;
    private final ClubMemberRepository clubMemberRepository;
    private final EventMapper eventMapper;

    @Transactional(readOnly = true)
    public List<Event> findAll() {
        return eventRepository.findAll();
    }

    @Cacheable(value = "events", key = "#id")
    @Transactional(readOnly = true)
    public Optional<Event> findById(Long id) {
        return eventRepository.findById(id);
    }

    @CacheEvict(value = "events", allEntries = true)
    @Transactional
    public Event create(Event event) {
        return eventRepository.save(event);
    }

    @CacheEvict(value = "events", allEntries = true)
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

    @CacheEvict(value = "events", allEntries = true)
    @Transactional
    public boolean delete(Long id) {
        if (!eventRepository.existsById(id)) return false;
        eventRepository.deleteById(id);
        return true;
    }

    @Cacheable(value = "events", key = "{#clubId, #page, #size}")
    @Transactional(readOnly = true)
    public Page<EventDto> findEventDtoByClubId(Long clubId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Event> events = eventRepository.findByClubId(clubId, pageable);
        return events.map(eventMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<EventDto> findAllEventDto(int page, int size, String email) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Event> events = eventRepository.findByDateTimeAfter(LocalDateTime.now(), pageable);
        return events.map(eventMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<EventDto> findRegisteredEventsByUser(String email, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<EventRegistration> registrations = eventRegistrationRepository.findByUserEmail(email, pageable);
        return registrations.map(reg -> eventMapper.toDto(reg.getEvent()));
    }

    @Transactional
    public void registerUser(Long eventId, String userEmail) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EventNotFoundException("Event not found: " + eventId));
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userEmail));
        if (eventRegistrationRepository.findByUserIdAndEventId(user.getId(), eventId).isPresent()) {
            throw new IllegalStateException("Already registered");
        }
        if (event.getMaxParticipants() != null &&
                eventRegistrationRepository.countByEventId(eventId) >= event.getMaxParticipants()) {
            throw new IllegalStateException("Event is full");
        }
        EventRegistration reg = new EventRegistration();
        reg.setEvent(event);
        reg.setUser(user);
        reg.setStatus(EventRegistration.RegistrationStatus.CONFIRMED);
        eventRegistrationRepository.save(reg);
    }

    @Transactional
    public void cancelRegistration(Long eventId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userEmail));
        EventRegistration reg = eventRegistrationRepository.findByUserIdAndEventId(user.getId(), eventId)
                .orElseThrow(() -> new IllegalStateException("Not registered"));
        eventRegistrationRepository.delete(reg);
    }

    @Transactional(readOnly = true)
    public boolean isUserRegistered(Long eventId, String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElse(null);
        if (user == null) return false;
        return eventRegistrationRepository.findByUserIdAndEventId(user.getId(), eventId).isPresent();
    }

    @CacheEvict(value = "events", allEntries = true)
    @Transactional
    public EventDto createEvent(Long clubId, CreateEventDto createEventDto, String userEmail) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ClubNotFoundException("Club not found", clubId));
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userEmail));

        if (!club.getOwner().getId().equals(user.getId()) &&
                !clubMemberRepository.existsByUserIdAndClubIdAndRole(user.getId(), clubId, ClubMember.MemberRole.ADMIN)) {
            throw new SecurityException("You don't have permission to create events in this club");
        }

        Event event = new Event();
        event.setClub(club);
        event.setTitle(createEventDto.getTitle());
        event.setAddress(createEventDto.getAddress());
        event.setDateTime(createEventDto.getDateTime());
        event.setMaxParticipants(createEventDto.getMaxParticipants());
        event.setStatus(createEventDto.getStatus() != null ? createEventDto.getStatus() : Event.EventStatus.PLANNED);

        Event saved = eventRepository.save(event);
        return eventMapper.toDto(saved);
    }

    @CacheEvict(value = "events", allEntries = true)
    @Transactional
    public Long updateEvent(Long eventId, UpdateEventDto updateEventDto, String userEmail) {
        Event event = eventRepository.findByIdWithClub(eventId)
                .orElseThrow(() -> new EventNotFoundException("Event not found: " + eventId));
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userEmail));
        Club club = event.getClub();
        if (!club.getOwner().getId().equals(user.getId()) &&
                !clubMemberRepository.existsByUserIdAndClubIdAndRole(user.getId(), club.getId(), ClubMember.MemberRole.ADMIN)) {
            throw new SecurityException("You don't have permission to edit this event");
        }
        event.setTitle(updateEventDto.getTitle());
        if (updateEventDto.getAddress() != null) event.setAddress(updateEventDto.getAddress());
        if (updateEventDto.getDateTime() != null) event.setDateTime(updateEventDto.getDateTime());
        if (updateEventDto.getMaxParticipants() != null) event.setMaxParticipants(updateEventDto.getMaxParticipants());
        if (updateEventDto.getStatus() != null) event.setStatus(updateEventDto.getStatus());
        eventRepository.save(event);
        return club.getId();
    }

    @CacheEvict(value = "events", allEntries = true)
    @Transactional
    public Long deleteEvent(Long eventId, String userEmail) {
        Event event = eventRepository.findByIdWithClub(eventId)
                .orElseThrow(() -> new EventNotFoundException("Event not found: " + eventId));
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userEmail));
        Club club = event.getClub();
        if (!club.getOwner().getId().equals(user.getId()) &&
                !clubMemberRepository.existsByUserIdAndClubIdAndRole(user.getId(), club.getId(), ClubMember.MemberRole.ADMIN)) {
            throw new SecurityException("You don't have permission to delete this event");
        }
        Long clubId = club.getId();
        eventRepository.delete(event);
        return clubId;
    }

    @Transactional(readOnly = true)
    public boolean canUserEditEvent(Long eventId, String userEmail) {
        Event event = eventRepository.findByIdWithClub(eventId).orElse(null);
        if (event == null) return false;
        User user = userRepository.findByEmail(userEmail).orElse(null);
        if (user == null) return false;
        Club club = event.getClub();
        return club.getOwner().getId().equals(user.getId()) ||
                clubMemberRepository.existsByUserIdAndClubIdAndRole(user.getId(), club.getId(), ClubMember.MemberRole.ADMIN);
    }
}