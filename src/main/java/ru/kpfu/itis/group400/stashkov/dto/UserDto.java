package ru.kpfu.itis.group400.stashkov.dto;

import java.time.LocalDateTime;
import ru.kpfu.itis.group400.stashkov.entity.Role;

public record UserDto(
    Long id, String email, String name, LocalDateTime registeredAt, Role role, boolean enabled) {}
