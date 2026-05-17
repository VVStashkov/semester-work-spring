package ru.kpfu.itis.group400.stashkov.repository;

import org.springframework.data.domain.Limit;
import ru.kpfu.itis.group400.stashkov.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    List<Tag> findAllByClubsCount(int clubsCount, Limit limit);
}