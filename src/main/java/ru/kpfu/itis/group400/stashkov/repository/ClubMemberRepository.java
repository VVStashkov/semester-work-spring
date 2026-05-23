package ru.kpfu.itis.group400.stashkov.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import ru.kpfu.itis.group400.stashkov.entity.ClubMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface ClubMemberRepository extends JpaRepository<ClubMember, Long> {
    List<ClubMember> findByClubId(Long clubId);
    Page<ClubMember> findByClubId(Long clubId, Pageable pageable);
    Optional<ClubMember> findByUserEmailAndClubId(String email, long clubId);
    boolean existsByUserIdAndClubId(Long userId, Long clubId);
    boolean existsByUserIdAndClubIdAndRole(Long userId, Long clubId, ClubMember.MemberRole role);
}