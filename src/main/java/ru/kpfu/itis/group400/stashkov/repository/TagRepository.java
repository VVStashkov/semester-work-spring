package ru.kpfu.itis.group400.stashkov.repository;

import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.kpfu.itis.group400.stashkov.entity.Tag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
    Page<Tag> findAllByOrderByClubsCountDesc(Pageable pageable);
    Set<Tag> findByNameIn(Collection<String> names);
    Optional<Tag> findByName(String name);
}