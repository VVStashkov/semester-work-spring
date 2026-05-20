package ru.kpfu.itis.group400.stashkov.service.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import ru.kpfu.itis.group400.stashkov.dto.UserDto;
import ru.kpfu.itis.group400.stashkov.entity.User;

@Component
public class UserMapper {

    public UserDto toDto(User user) {
        if (user == null) return null;

        return new UserDto(user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRegisteredAt(),
                user.getRole(),
                user.isEnabled());
    }

}
