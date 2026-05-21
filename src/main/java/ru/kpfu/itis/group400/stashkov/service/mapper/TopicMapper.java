package ru.kpfu.itis.group400.stashkov.service.mapper;

import org.springframework.stereotype.Component;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.CreateTopicRequestDto;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.TopicDto;
import ru.kpfu.itis.group400.stashkov.entity.Club;
import ru.kpfu.itis.group400.stashkov.entity.Topic;
import ru.kpfu.itis.group400.stashkov.entity.User;


import java.util.List;

@Component
public class TopicMapper {

    public TopicDto toDto(Topic topic) {
        if (topic == null) return null;
        TopicDto dto = new TopicDto();
        dto.setId(topic.getId());
        dto.setTitle(topic.getTitle());
        dto.setContent(topic.getContent());
        dto.setCreatedAt(topic.getCreatedAt());
        dto.setAuthorId(topic.getAuthor().getId());
        dto.setAuthorName(topic.getAuthor().getName());
        dto.setClubId(topic.getClub().getId());
        dto.setImageUrls(topic.getImageUrls());
        dto.setCommentCount(topic.getComments().size());
        return dto;
    }

    public Topic toEntity(CreateTopicRequestDto dto, User author, Club club, List<String> imageUrls) {
        Topic topic = new Topic();
        topic.setTitle(dto.getTitle());
        topic.setContent(dto.getContent());
        topic.setAuthor(author);
        topic.setClub(club);
        topic.setImageUrls(imageUrls);
        return topic;
    }
}