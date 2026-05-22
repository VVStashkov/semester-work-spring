package ru.kpfu.itis.group400.stashkov.controller.rest;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.kpfu.itis.group400.stashkov.api.generated.api.CommentApi;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.CommentDto;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.CreateCommentRequestDto;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.PageCommentDto;
import ru.kpfu.itis.group400.stashkov.service.CommentService;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentRestController implements CommentApi {

    private final CommentService commentService;

    @Override
    public ResponseEntity<PageCommentDto> getCommentsByTopic(Long topicId, Integer page, Integer size) {
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 10;
        Page<CommentDto> commentDtoPage = commentService.getCommentsByTopicId(topicId, pageNum, pageSize);

        PageCommentDto pageCommentDto = new PageCommentDto();
        pageCommentDto.setContent(commentDtoPage.getContent());
        pageCommentDto.setTotalPages(commentDtoPage.getTotalPages());
        pageCommentDto.setTotalElements((int) commentDtoPage.getTotalElements());
        pageCommentDto.setSize(commentDtoPage.getSize());
        pageCommentDto.setNumber(commentDtoPage.getNumber());
        return ResponseEntity.ok(pageCommentDto);
    }

    @Override
    public ResponseEntity<CommentDto> addComment(@Valid CreateCommentRequestDto createCommentRequestDto) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        if (email == null || "anonymousUser".equals(email)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        CommentDto comment = commentService.addComment(
                createCommentRequestDto.getTopicId(),
                createCommentRequestDto.getText(),
                email
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(comment);
    }
}