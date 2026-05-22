package ru.kpfu.itis.group400.stashkov.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.kpfu.itis.group400.stashkov.entity.EventRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface EventRegistrationRepository extends JpaRepository<EventRegistration, Long> {
    Optional<EventRegistration> findByUserIdAndEventId(Long userId, Long eventId);
    List<EventRegistration> findByEventId(Long eventId);
    Page<EventRegistration> findByEventId(Long eventId, Pageable pageable);
    List<EventRegistration> findByUserId(Long userId);
    Page<EventRegistration> findByUserEmail(String email, Pageable pageable);
    Page<EventRegistration> findByUserId(Long userId, Pageable pageable);
    long countByEventId(Long eventId);
}