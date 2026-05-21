package ru.kpfu.itis.group400.stashkov.service.mapper;

import org.springframework.stereotype.Service;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.CommentDto;
import ru.kpfu.itis.group400.stashkov.dto.CommentWithAuthorDto;
import ru.kpfu.itis.group400.stashkov.entity.Comment;

@Service
public class CommentMapper {

    public CommentDto toCommentDto(CommentWithAuthorDto dto) {
        CommentDto result = new CommentDto();
        result.setId(dto.id());
        result.setText(dto.text());
        result.setCreatedAt(dto.createdAt());
        result.setAuthorId(dto.authorId());
        result.setAuthorName(dto.authorName());
        return result;
    }

    public CommentDto toCommentDto(Comment comment) {
        CommentDto dto = new CommentDto();
        dto.setId(comment.getId());
        dto.setText(comment.getText());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setAuthorId(comment.getAuthor().getId());
        dto.setAuthorName(comment.getAuthor().getName());
        return dto;
    }

}
