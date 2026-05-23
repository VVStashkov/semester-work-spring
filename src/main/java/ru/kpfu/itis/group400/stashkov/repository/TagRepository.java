package ru.kpfu.itis.group400.stashkov.repository;

import java.util.Collection;
import java.util.Optional;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.kpfu.itis.group400.stashkov.entity.Tag;

@Repository
public interface TagRepository extends JpaRepository<Tag, Long> {
  Page<Tag> findAllByOrderByClubsCountDesc(Pageable pageable);

  Set<Tag> findByNameIn(Collection<String> names);

  Optional<Tag> findByName(String name);
}
