package ru.kpfu.itis.group400.stashkov.service.mapper;

import org.springframework.stereotype.Component;
import ru.kpfu.itis.group400.stashkov.api.generated.dto.UserDto;
import ru.kpfu.itis.group400.stashkov.entity.Role;
import ru.kpfu.itis.group400.stashkov.entity.User;

@Component
public class UserMapper {

    public UserDto toDto(User user) {
        if (user == null) return null;
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());
        dto.setRegisteredAt(user.getRegisteredAt());
        dto.setRole(user.getRole().name());
        dto.setEnabled(user.isEnabled());
        return dto;
    }
}