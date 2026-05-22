package ru.kpfu.itis.group400.stashkov.controller.rest;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import ru.kpfu.itis.group400.stashkov.api.generated.api.TopicApi;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.PageShortTopicDto;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.ShortTopicDto;
import ru.kpfu.itis.group400.stashkov.service.TopicService;

@RestController
@RequiredArgsConstructor
public class TopicApiController implements TopicApi {

    private final TopicService topicService;

    @Override
    public ResponseEntity<PageShortTopicDto> getTopicsByClub(Long clubId, Integer page, Integer size) {
        int pageNum = page != null ? page : 0;
        int pageSize = size != null ? size : 10;
        Page<ShortTopicDto> topicPage = topicService.findShortTopicsByClubId(clubId, pageNum, pageSize);
        PageShortTopicDto result = new PageShortTopicDto();
        result.setContent(topicPage.getContent());
        result.setTotalPages(topicPage.getTotalPages());
        result.setTotalElements((int) topicPage.getTotalElements());
        result.setSize(topicPage.getSize());
        result.setNumber(topicPage.getNumber());
        return ResponseEntity.ok(result);
    }
}