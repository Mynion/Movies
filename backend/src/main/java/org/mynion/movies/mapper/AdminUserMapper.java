package org.mynion.movies.mapper;

import org.mynion.movies.dto.admin.AdminUserResponseDto;
import org.mynion.movies.entity.User;
import org.springframework.stereotype.Component;

@Component
public class AdminUserMapper {

    public AdminUserResponseDto toDto(User user, boolean banned) {
        return new AdminUserResponseDto(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole(),
                user.getCreatedAt(),
                banned
        );
    }
}