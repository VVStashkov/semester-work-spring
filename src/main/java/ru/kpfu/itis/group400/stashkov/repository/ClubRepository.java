package ru.kpfu.itis.group400.stashkov.repository;

import ru.kpfu.itis.group400.stashkov.entity.Club;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ClubRepository extends JpaRepository<Club, Long> {
    List<Club> findByOwnerId(Long ownerId);
}