package org.mynion.movies.service;

import org.mynion.movies.dto.admin.BanUserRequestDto;
import org.mynion.movies.dto.admin.UserBanResponseDto;
import org.mynion.movies.entity.User;
import org.mynion.movies.entity.UserBan;
import org.mynion.movies.enums.UserRole;
import org.mynion.movies.exception.*;
import org.mynion.movies.mapper.UserBanMapper;
import org.mynion.movies.repository.UserBanRepository;
import org.mynion.movies.repository.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;

@Service
public class UserBanService {
    private final UserBanRepository userBanRepository;
    private final UserRepo userRepo;
    private final UserBanMapper userBanMapper;

    public UserBanService(UserBanRepository userBanRepository, UserRepo userRepo,
                          UserBanMapper userBanMapper) {
        this.userBanRepository = userBanRepository;
        this.userRepo = userRepo;
        this.userBanMapper = userBanMapper;
    }

    @Transactional(readOnly = true)
    public boolean isBanned(Long userId) {
        return !userBanRepository.findActiveBans(userId, Instant.now()).isEmpty();
    }

    @Transactional
    public UserBanResponseDto banUser(Long userId, Long adminId, BanUserRequestDto request) {
        User user = userRepo.findByIdForUpdate(userId).orElseThrow(UserNotFoundException::new);
        if (user.getRole() == UserRole.ADMIN) throw new AdminBanException();
        if (isBanned(userId)) throw new UserAlreadyBannedException();
        User admin = userRepo.findById(adminId).orElseThrow(UserNotFoundException::new);
        Instant now = Instant.now();
        if (request.expiresAt() != null && !request.expiresAt().isAfter(now)) {
            throw new InvalidBanExpirationException();
        }
        UserBan ban = new UserBan();
        ban.setUser(user);
        ban.setAdmin(admin);
        ban.setReason(request.reason().trim());
        ban.setCreatedAt(now);
        ban.setExpiresAt(request.expiresAt());
        return userBanMapper.toDto(userBanRepository.saveAndFlush(ban));
    }

    @Transactional
    public void unbanUser(Long userId, Long adminId) {
        userRepo.findByIdForUpdate(userId).orElseThrow(UserNotFoundException::new);
        List<UserBan> activeBans = userBanRepository.findActiveBans(userId, Instant.now());
        if (activeBans.isEmpty()) throw new UserNotBannedException();
        User admin = userRepo.findById(adminId).orElseThrow(UserNotFoundException::new);
        Instant now = Instant.now();
        for (UserBan ban : activeBans) {
            ban.setRevokedAt(now);
            ban.setRevokedBy(admin);
        }
    }

    @Transactional(readOnly = true)
    public List<UserBanResponseDto> getBanHistory(Long userId) {
        if (!userRepo.existsById(userId)) throw new UserNotFoundException();
        return userBanRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream().map(userBanMapper::toDto).toList();
    }
}
