package ru.kpfu.itis.group400.stashkov.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.kpfu.itis.group400.stashkov.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    List<Event> findByClubId(Long clubId);
    Page<Event> findByClubId(Long clubId, Pageable pageable);
    List<Event> findByDateTimeAfter(LocalDateTime dateTime);
    Page<Event> findByDateTimeAfter(LocalDateTime dateTime, Pageable pageable);
}