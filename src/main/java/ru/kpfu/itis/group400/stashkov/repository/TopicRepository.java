package ru.kpfu.itis.group400.stashkov.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.kpfu.itis.group400.stashkov.dto.ShortTopicDto;
import ru.kpfu.itis.group400.stashkov.entity.Topic;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Long> {
    List<Topic> findByClubIdOrderByCreatedAtDesc(Long clubId);
    Page<Topic> findByClubIdOrderByCreatedAtDesc(Long clubId, Pageable pageable);

    @Query(value = "SELECT * FROM topics " +
            "WHERE club_id = :clubId AND similarity(title, :title) > 0.3 " +
            "ORDER BY similarity(title, :title) DESC",
            countQuery = "SELECT count(*) FROM topics WHERE club_id = :clubId AND similarity(title, :title) > 0.3",
            nativeQuery = true)
    Page<Topic> findByClubIdAndTitleOrderByCreatedAtDesc(@Param("clubId") Long clubId,
                                                         @Param("title") String title,
                                                         Pageable pageable);

    @Query("SELECT t FROM Topic t LEFT JOIN FETCH t.imageUrls WHERE t.id = :topicId")
    Optional<Topic> findTopicWithImagesById(@Param("topicId") Long topicId);

    @Query("SELECT new ru.kpfu.itis.group400.stashkov.dto.ShortTopicDto(" +
            "t.id, t.title, t.content, t.createdAt, t.club.id, " +
            "(SELECT COUNT(c) FROM Comment c WHERE c.topic = t)) " +
            "FROM Topic t WHERE t.club.id = :clubId")
    Page<ShortTopicDto> findTopicDtosByClubId(@Param("clubId") Long clubId, Pageable pageable);

    List<Topic> findByAuthorId(Long authorId);
    List<Topic> findByAuthorName(String authorName);
}