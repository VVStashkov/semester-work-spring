package ru.kpfu.itis.group400.stashkov.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.ShortTopicDto;
import ru.kpfu.itis.group400.stashkov.dto.CreateTopicDto;
import ru.kpfu.itis.group400.stashkov.dto.TopicDto;
import ru.kpfu.itis.group400.stashkov.entity.Club;
import ru.kpfu.itis.group400.stashkov.entity.ClubMember;
import ru.kpfu.itis.group400.stashkov.entity.Topic;
import ru.kpfu.itis.group400.stashkov.entity.User;
import ru.kpfu.itis.group400.stashkov.exception.ClubNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.TopicNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.TopicServiceException;
import ru.kpfu.itis.group400.stashkov.exception.UserNotFoundException;
import ru.kpfu.itis.group400.stashkov.repository.ClubRepository;
import ru.kpfu.itis.group400.stashkov.repository.CommentRepository;
import ru.kpfu.itis.group400.stashkov.repository.TopicRepository;
import ru.kpfu.itis.group400.stashkov.repository.UserRepository;
import ru.kpfu.itis.group400.stashkov.service.mapper.TopicMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TopicService {

    private final TopicRepository topicRepository;
    private final ClubRepository clubRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final TopicMapper topicMapper;

    @Value("${upload.path:./uploads}")
    private String uploadPath;

    @CacheEvict(value = "topics", allEntries = true)
    @Transactional
    public TopicDto createTopic(Long clubId, CreateTopicDto createTopicDto, String authorEmail) {
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ClubNotFoundException("Club not found", clubId));
        User author = userRepository.findByEmail(authorEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + authorEmail));

        List<String> savedImageUrls = saveImages(createTopicDto.images());
        Topic topic = topicMapper.toEntity(createTopicDto, author, club, savedImageUrls);

        Topic saved = topicRepository.save(topic);
        return topicMapper.toDto(saved);
    }

    private List<String> saveImages(List<MultipartFile> images) {
        List<String> urls = new ArrayList<>();
        if (images == null || images.isEmpty()) return urls;
        try {
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) Files.createDirectories(uploadDir);
            for (MultipartFile image : images) {
                if (image != null && !image.isEmpty()) {
                    String filename = UUID.randomUUID() + "_" + image.getOriginalFilename();
                    Path filePath = uploadDir.resolve(filename);
                    image.transferTo(filePath.toFile());
                    urls.add("/uploads/" + filename);
                }
            }
        } catch (IOException e) {
            log.error("Failed to save images", e);
            throw new TopicServiceException("Failed to save images", e);
        }
        return urls;
    }

    @Cacheable(value = "topics", key = "#id")
    @Transactional(readOnly = true)
    public TopicDto findTopicById(Long id) {
        Topic topic = topicRepository.findTopicWithImagesById(id)
                .orElseThrow(() -> new TopicNotFoundException("Topic not found with id: " + id));
        Long commentCount = commentRepository.countByTopicId(id);
        if (topic == null) {
            throw new TopicNotFoundException("Topic not found with id: " + id);
        }
        return new TopicDto(
                topic.getId(),
                topic.getTitle(),
                topic.getContent(),
                topic.getCreatedAt(),
                topic.getAuthor().getId(),
                topic.getAuthor().getName(),
                topic.getClub().getId(),
                List.copyOf(topic.getImageUrls()),
                commentCount
        );
    }

    @Cacheable(value = "topics", key = "{#clubId, #page, #size}")
    @Transactional(readOnly = true)
    public Page<ShortTopicDto> findShortTopicsByClubId(Long clubId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        return topicRepository.findTopicDtosByClubId(clubId, pageable).map(topicMapper::toShortDto);
    }

    @CacheEvict(value = "topics", allEntries = true)
    @Transactional
    public void deleteTopic(Long topicId, String currentUserEmail) {
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new TopicNotFoundException("Topic not found with id: " + topicId));

        User user = userRepository.findByEmail(currentUserEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + currentUserEmail));

        if (!isAuthorized(topic, user)) {
            throw new SecurityException("You are not allowed to delete this topic");
        }

        for (String url : topic.getImageUrls()) {
            try {
                Path filePath = Paths.get(uploadPath).resolve(Paths.get(url).getFileName());
                Files.deleteIfExists(filePath);
            } catch (IOException e) {
                log.warn("Failed to delete image file: {}", url, e);
            }
        }

        topicRepository.delete(topic);
        log.info("Topic {} deleted by {}", topicId, currentUserEmail);
    }

    @Transactional(readOnly = true)
    public boolean canDeleteTopic(Long topicId, String userEmail) {
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new TopicNotFoundException("Topic not found"));
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found"));

        return isAuthorized(topic, user);
    }

    private boolean isAuthorized(Topic topic, User user) {
        boolean isAuthor = topic.getAuthor().getId().equals(user.getId());
        boolean isClubAdmin = topic.getClub().getMembers().stream()
                .anyMatch(cm -> cm.getUser().getId().equals(user.getId()) && cm.getRole() == ClubMember.MemberRole.ADMIN);
        boolean isClubOwner = topic.getClub().getOwner().getId().equals(user.getId());

        return  isAuthor || isClubAdmin || isClubOwner;
    }
}