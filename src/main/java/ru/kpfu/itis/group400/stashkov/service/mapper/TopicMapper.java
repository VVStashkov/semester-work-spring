package ru.kpfu.itis.group400.stashkov.service.mapper;

import org.springframework.stereotype.Component;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.ShortTopicDto;
import ru.kpfu.itis.group400.stashkov.dto.CreateTopicDto;
import ru.kpfu.itis.group400.stashkov.dto.TopicDto;
import ru.kpfu.itis.group400.stashkov.entity.Club;
import ru.kpfu.itis.group400.stashkov.entity.Topic;
import ru.kpfu.itis.group400.stashkov.entity.User;

import java.util.List;

@Component
public class TopicMapper {

    public TopicDto toDto(Topic topic) {
        if (topic == null) return null;
        return new TopicDto(
                topic.getId(),
                topic.getTitle(),
                topic.getContent(),
                topic.getCreatedAt(),
                topic.getAuthor().getId(),
                topic.getAuthor().getName(),
                topic.getClub().getId(),
                topic.getImageUrls(),
                (long) topic.getComments().size()
        );
    }

    public ShortTopicDto toShortDto(ru.kpfu.itis.group400.stashkov.dto.ShortTopicDto topic) {
        if (topic == null) return null;
        ShortTopicDto shortTopicDto = new ShortTopicDto();
        shortTopicDto.setId(topic.id());
        shortTopicDto.setTitle(topic.title());
        shortTopicDto.setContent(topic.content());
        shortTopicDto.setCreatedAt(topic.createdAt());
        shortTopicDto.setClubId(topic.clubId());
        shortTopicDto.setCommentCount(topic.commentCount() != null ? topic.commentCount().intValue() : 0);
        return shortTopicDto;
    }

    public Topic toEntity(CreateTopicDto dto, User author, Club club, List<String> imagePaths) {
        Topic topic = new Topic();
        topic.setTitle(dto.title());
        topic.setContent(dto.content());
        topic.setAuthor(author);
        topic.setClub(club);
        topic.setImageUrls(imagePaths);
        return topic;
    }
}