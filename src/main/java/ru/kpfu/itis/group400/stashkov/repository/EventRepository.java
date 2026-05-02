package ru.kpfu.itis.group400.stashkov.repository;

import ru.kpfu.itis.group400.stashkov.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByClubId(Long clubId);
    List<Event> findByDateTimeAfter(LocalDateTime dateTime);
}