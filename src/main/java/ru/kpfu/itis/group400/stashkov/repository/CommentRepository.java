package ru.kpfu.itis.group400.stashkov.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ru.kpfu.itis.group400.stashkov.dto.CommentWithAuthorDto;
import ru.kpfu.itis.group400.stashkov.entity.Comment;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
  List<Comment> findByTopicIdOrderByCreatedAtAsc(Long topicId);

  Page<Comment> findByTopicIdOrderByCreatedAtAsc(Long topicId, Pageable pageable);

  @Query(
      "SELECT new ru.kpfu.itis.group400.stashkov.dto.CommentWithAuthorDto("
          + "c.id, c.text, c.createdAt, a.id, a.name) "
          + "FROM Comment c JOIN c.author a "
          + "WHERE c.topic.id = :topicId")
  Page<CommentWithAuthorDto> findCommentsByTopicId(
      @Param("topicId") Long topicId, Pageable pageable);

  long countByTopicId(Long topicId);
}
