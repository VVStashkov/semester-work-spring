package ru.kpfu.itis.group400.stashkov.service.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kpfu.itis.group400.stashkov.dto.ClubDto;
import ru.kpfu.itis.group400.stashkov.dto.CreateClubDto;
import ru.kpfu.itis.group400.stashkov.entity.Club;
import ru.kpfu.itis.group400.stashkov.entity.Tag;
import ru.kpfu.itis.group400.stashkov.entity.User;
import ru.kpfu.itis.group400.stashkov.repository.TagRepository;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ClubMapper {

    private final TagRepository tagRepository;

    public ClubDto toDto(Club club) {
        if (club == null) return null;
        return new ClubDto(
                club.getId(),
                club.getName(),
                club.getDescription(),
                club.getCreatedAt(),
                club.getTags().stream().map(Tag::getName).collect(Collectors.toSet())
        );
    }

    public Club toEntity(CreateClubDto createClubDto, User owner) {
        Club club = new Club();
        club.setName(createClubDto.name());
        club.setDescription(createClubDto.description());
        club.setOwner(owner);
        Set<Tag> tags = parseTags(createClubDto.tagNames());
        club.setTags(tags);
        return club;
    }

    private Set<Tag> parseTags(String tagNames) {
        if (tagNames == null || tagNames.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(tagNames.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(tagName -> tagRepository.findByName(tagName)
                        .orElseGet(() -> {
                            Tag newTag = new Tag();
                            newTag.setName(tagName);
                            return tagRepository.save(newTag);
                        }))
                .collect(Collectors.toSet());
    }
}