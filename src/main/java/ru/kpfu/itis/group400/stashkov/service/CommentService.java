package ru.kpfu.itis.group400.stashkov.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.CommentDto;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.PageCommentDto;
import ru.kpfu.itis.group400.stashkov.dto.CommentWithAuthorDto;
import ru.kpfu.itis.group400.stashkov.entity.Comment;
import ru.kpfu.itis.group400.stashkov.entity.Topic;
import ru.kpfu.itis.group400.stashkov.entity.User;
import ru.kpfu.itis.group400.stashkov.exception.TopicNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.UserNotFoundException;
import ru.kpfu.itis.group400.stashkov.repository.CommentRepository;
import ru.kpfu.itis.group400.stashkov.repository.TopicRepository;
import ru.kpfu.itis.group400.stashkov.repository.UserRepository;
import ru.kpfu.itis.group400.stashkov.service.mapper.CommentMapper;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {

  private final CommentRepository commentRepository;
  private final TopicRepository topicRepository;
  private final UserRepository userRepository;
  private final CommentMapper commentMapper;

    @Cacheable(value = "comments", key = "{#topicId, #page, #size}")
    @Transactional(readOnly = true)
    public PageCommentDto getCommentsPageDtoByTopicId(Long topicId, int page, int size) {
        Page<CommentDto> pageDto = getCommentsByTopicId(topicId, page, size); // существующий метод
        PageCommentDto result = new PageCommentDto();
        result.setContent(pageDto.getContent());
        result.setTotalPages(pageDto.getTotalPages());
        result.setTotalElements((int) pageDto.getTotalElements());
        result.setSize(pageDto.getSize());
        result.setNumber(pageDto.getNumber());
        return result;
    }

    @CacheEvict(value = "comments", allEntries = true)
    public Page<CommentDto> getCommentsByTopicId(Long topicId, int page, int size) {
    if (!topicRepository.existsById(topicId)) {
      throw new TopicNotFoundException("Topic not found with id: " + topicId);
    }
    Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").ascending());
    Page<CommentWithAuthorDto> commentsWithAuthor =
        commentRepository.findCommentsByTopicId(topicId, pageable);
    return commentsWithAuthor.map(commentMapper::toCommentDto);
    }

  @Transactional
  public CommentDto addComment(Long topicId, String text, String authorEmail) {
    Topic topic =
        topicRepository
            .findById(topicId)
            .orElseThrow(() -> new TopicNotFoundException("Topic not found: " + topicId));
    User author =
        userRepository
            .findByEmail(authorEmail)
            .orElseThrow(() -> new UserNotFoundException("User not found: " + authorEmail));

    Comment comment = new Comment();
    comment.setTopic(topic);
    comment.setAuthor(author);
    comment.setText(text);

    Comment saved = commentRepository.save(comment);
    log.info("Comment added to topic {} by {}", topicId, authorEmail);
    return commentMapper.toCommentDto(saved);
  }
}
