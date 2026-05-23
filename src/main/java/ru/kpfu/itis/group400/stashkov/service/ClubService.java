package ru.kpfu.itis.group400.stashkov.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Limit;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kpfu.itis.group400.stashkov.dto.ClubDto;
import ru.kpfu.itis.group400.stashkov.dto.CreateClubDto;
import ru.kpfu.itis.group400.stashkov.entity.Club;
import ru.kpfu.itis.group400.stashkov.entity.ClubMember;
import ru.kpfu.itis.group400.stashkov.entity.Tag;
import ru.kpfu.itis.group400.stashkov.entity.User;
import ru.kpfu.itis.group400.stashkov.exception.ClubNotFoundException;
import ru.kpfu.itis.group400.stashkov.exception.UserNotFoundException;
import ru.kpfu.itis.group400.stashkov.repository.ClubMemberRepository;
import ru.kpfu.itis.group400.stashkov.repository.ClubRepository;
import ru.kpfu.itis.group400.stashkov.repository.TagRepository;
import ru.kpfu.itis.group400.stashkov.repository.UserRepository;
import ru.kpfu.itis.group400.stashkov.service.mapper.ClubMapper;

import java.util.List;


@Service
@Slf4j
@RequiredArgsConstructor
public class ClubService {

    private final UserService userService;
    private final UserRepository userRepository;
    private final ClubRepository clubRepository;
    private final ClubMemberRepository clubMemberRepository;
    private final TagRepository tagRepository;
    private final ClubMapper clubMapper;

    @Transactional(readOnly = true)
    public Page<ClubDto> findAllClub(Pageable pageable) {
        return clubRepository.findAll(pageable).map(clubMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<ClubDto> searchClubByNameAndTags(String name, List<String> tags, Pageable pageable) {
        if ((name == null || name.isEmpty()) && (tags == null || tags.isEmpty())) {
            log.info("name or tags is null or empty, use findClubsWithMembersAboveAverage");
            return clubRepository.findClubsWithMembersAboveAverage(pageable).map(clubMapper::toDto);
        }
        if (name == null || name.isEmpty()) {
            log.info("name is empty, use findByTagNamesPageable");
            return clubRepository.findByTagNamesPageable(tags, pageable).map(clubMapper::toDto);
        }

        if (tags == null || tags.isEmpty()) {
            log.info("tags is null or empty, use findByNamePageable");
            return clubRepository.findByNamePageable(name, pageable).map(clubMapper::toDto);
        }
        return clubRepository.findByNameAndTagNamesPageable(name, tags, pageable).map(clubMapper::toDto);
    }

    @Cacheable(value = "clubs", key = "#id")
    @Transactional
    public ClubDto findClubById(Long id) {
        return clubRepository.findById(id).map(clubMapper::toDto)
                .orElseThrow(() -> new ClubNotFoundException("club not found"));
    }

    @CacheEvict(value = "clubs", allEntries = true)
    @Transactional
    public ClubDto createClub(CreateClubDto createClubDto, String emailCreator) {
        User user = userRepository.findByEmail(emailCreator)
                .orElseThrow(() -> new UserNotFoundException("user not found for email " + emailCreator));
        Club club = clubMapper.toEntity(createClubDto, user);
        Club savedClub = clubRepository.save(club);

        ClubMember adminMember = new ClubMember();
        adminMember.setUser(user);
        adminMember.setClub(savedClub);
        adminMember.setRole(ClubMember.MemberRole.ADMIN);
        clubMemberRepository.save(adminMember);

        return clubMapper.toDto(savedClub);
    }

    @Transactional
    public void joinClub(Long clubId, String userEmail) {

        User user = userRepository.findByEmail(userEmail).orElseThrow(
                () -> new UserNotFoundException("user not found for email " + userEmail));

        if (clubMemberRepository.existsByUserIdAndClubId(user.getId(), clubId)) {
            throw new IllegalStateException("User already joined this club");
        }
        Club club = getClubEntity(clubId);
        ClubMember member = new ClubMember();
        member.setUser(user);
        member.setClub(club);
        member.setRole(ClubMember.MemberRole.MEMBER);
        clubMemberRepository.save(member);
    }

    @Transactional
    public void leaveClub(Long clubId, String userEmail) {
        User user = userRepository.findByEmail(userEmail).orElseThrow(
                () -> new UserNotFoundException("user not found for email " + userEmail));
        ClubMember member = clubMemberRepository.findByUserEmailAndClubId(userEmail, clubId)
                .orElseThrow(() -> new IllegalStateException("User not a member of this club"));
        clubMemberRepository.delete(member);
    }

    @Transactional(readOnly = true)
    public boolean isMember(String userEmail, Long clubId) {
        User user = userService.findByEmail(userEmail);
        return clubMemberRepository.existsByUserIdAndClubId(user.getId(), clubId);
    }

    @Transactional(readOnly = true)
    public Page<ClubDto> findUserClubs(String email, Pageable pageable) {
        userService.findByEmail(email);
        return clubRepository.findUserClubs(email, pageable).map(clubMapper::toDto);
    }

    @Transactional(readOnly = true)
    public Page<String> getAllTagNames(Pageable pageable) {
        return tagRepository.findAllByOrderByClubsCountDesc(pageable).map(Tag::getName);
    }

    @Transactional(readOnly = true)
    public boolean canUserManageClub(Long clubId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userEmail));
        Club club = clubRepository.findById(clubId)
                .orElseThrow(() -> new ClubNotFoundException("Club not found", clubId));
        boolean isOwner = club.getOwner().getId().equals(user.getId());
        boolean isAdmin = clubMemberRepository.existsByUserIdAndClubIdAndRole(user.getId(), clubId, ClubMember.MemberRole.ADMIN);
        return isOwner || isAdmin;
    }

    public Club getClubEntity(Long id) {
        return clubRepository.findById(id)
                .orElseThrow(() -> new ClubNotFoundException("Club not found", id));
    }

}
