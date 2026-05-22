package ru.kpfu.itis.group400.stashkov.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.kpfu.itis.group400.stashkov.entity.Club;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.kpfu.itis.group400.stashkov.entity.User;

import java.util.List;

@Repository
public interface ClubRepository extends JpaRepository<Club, Long> {

    @Query("SELECT c FROM Club c " +
            "WHERE (SELECT COUNT(m) FROM ClubMember m WHERE m.club = c) > " +
            "(SELECT COUNT(m2) * 1.0 / COUNT(DISTINCT m2.club) FROM ClubMember m2)")
    Page<Club> findClubsWithMembersAboveAverage(Pageable pageable);

    Page<Club> findAll(Pageable pageable);

    @Query(value = "SELECT * FROM clubs " +
            "WHERE similarity(name, :clubName) > 0.3 " +
            "ORDER BY similarity(name, :clubName) DESC",
            nativeQuery = true)
    List<Club> findByName(@Param("clubName") String clubName);

    @Query(value = "SELECT * FROM clubs " +
            "WHERE similarity(name, :clubName) > 0.3 " +
            "ORDER BY similarity(name, :clubName) DESC",
            countQuery = "SELECT count(*) FROM clubs WHERE similarity(name, :clubName) > 0.3",
            nativeQuery = true)
    Page<Club> findByNamePageable(@Param("clubName") String clubName, Pageable pageable);

    @Query(value = "SELECT DISTINCT c FROM Club c " +
            "JOIN c.tags t " +
            "WHERE LOWER(t.name) IN :tagNames")
    List<Club> findByTagNames(@Param("tagNames") List<String> tagNames);

    @Query(value = "SELECT DISTINCT c FROM Club c " +
            "JOIN c.tags t " +
            "WHERE LOWER(t.name) IN :tagNames")
    Page<Club> findByTagNamesPageable(@Param("tagNames") List<String> tagNames, Pageable pageable);

    @Query(value = "SELECT c.* FROM clubs c " +
            "WHERE c.id IN (" +
            "    SELECT ct.club_id FROM club_tags ct " +
            "    JOIN tags t ON t.id = ct.tag_id " +
            "    WHERE LOWER(t.name) IN :tagNames" +
            ") " +
            "AND similarity(c.name, :clubName) > 0.3 " +
            "ORDER BY similarity(c.name, :clubName) DESC",
            countQuery = "SELECT count(*) FROM clubs c " +
                    "WHERE c.id IN (" +
                    "    SELECT ct.club_id FROM club_tags ct " +
                    "    JOIN tags t ON t.id = ct.tag_id " +
                    "    WHERE LOWER(t.name) IN :tagNames" +
                    ") " +
                    "AND similarity(c.name, :clubName) > 0.3",
            nativeQuery = true)
    Page<Club> findByNameAndTagNamesPageable(
            @Param("clubName") String clubName,
            @Param("tagNames") List<String> tagNames,
            Pageable pageable
    );

    @Query("SELECT DISTINCT c FROM Club c " +
            "LEFT JOIN ClubMember cm ON cm.club = c " +
            "WHERE c.owner.email = :email OR cm.user.email = :email")
    Page<Club> findUserClubs(String email, Pageable pageable);

}