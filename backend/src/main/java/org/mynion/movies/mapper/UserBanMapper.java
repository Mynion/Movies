package org.mynion.movies.mapper;

import org.mynion.movies.dto.admin.UserBanResponseDto;
import org.mynion.movies.entity.UserBan;
import org.springframework.stereotype.Component;

@Component
public class UserBanMapper {
    public UserBanResponseDto toDto(UserBan ban) {
        return new UserBanResponseDto(ban.getId(), ban.getUser().getId(),
                ban.getAdmin().getId(), ban.getAdmin().getUsername(), ban.getReason(),
                ban.getCreatedAt(), ban.getExpiresAt(), ban.getRevokedAt(),
                ban.getRevokedBy() == null ? null : ban.getRevokedBy().getId(), ban.isActive());
    }
}
