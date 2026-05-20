package ru.kpfu.itis.group400.stashkov.service.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kpfu.itis.group400.stashkov.dto.ClubDto;
import ru.kpfu.itis.group400.stashkov.entity.Club;

@Component
public class ClubMapper {

    public ClubDto toDto(Club club) {
        if (club == null) return null;

        return new ClubDto(club.getId(),
                club.getName(),
                club.getDescription(),
                club.getCreatedAt());
    }

}
