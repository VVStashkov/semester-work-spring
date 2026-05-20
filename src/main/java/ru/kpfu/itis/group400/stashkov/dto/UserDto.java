package ru.kpfu.itis.group400.stashkov.dto;

import ru.kpfu.itis.group400.stashkov.entity.Role;

import java.time.LocalDateTime;

public record UserDto(Long id,
                      String email,
                      String name,
                      LocalDateTime registeredAt,
                      Role role,
                      boolean enabled) {
}
