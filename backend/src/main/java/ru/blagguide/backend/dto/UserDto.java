package ru.blagguide.backend.dto;

import ru.blagguide.backend.entity.User;

import java.time.LocalDateTime;

public record UserDto(
        Long id,
        String username,
        String role,
        LocalDateTime createdAt
) {
    public static UserDto from(User user) {
        return new UserDto(
                user.getId(),
                user.getUsername(),
                user.getRole(),
                user.getCreatedAt()
        );
    }
}
