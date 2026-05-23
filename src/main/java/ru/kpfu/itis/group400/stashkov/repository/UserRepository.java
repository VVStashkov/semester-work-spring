package ru.kpfu.itis.group400.stashkov.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.kpfu.itis.group400.stashkov.entity.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByEmail(String email);

  boolean existsByEmail(String email);

  Optional<User> findByVerificationCode(String verificationCode);

  Optional<User> findByName(String name);

  Optional<User> findById(long id);

  Page<User> findByName(String name, Pageable pageable);

  Page<User> findAllBy(Pageable pageable);
}
