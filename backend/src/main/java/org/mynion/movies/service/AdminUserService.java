package org.mynion.movies.service;

import org.mynion.movies.dto.admin.AdminUserResponseDto;
import org.mynion.movies.entity.User;
import org.mynion.movies.enums.UserRole;
import org.mynion.movies.exception.UserNotFoundException;
import org.mynion.movies.mapper.AdminUserMapper;
import org.mynion.movies.repository.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminUserService {

    private final UserRepo userRepo;
    private final AdminUserMapper adminUserMapper;
    private final UserBanService userBanService;

    public AdminUserService(
            UserRepo userRepo,
            AdminUserMapper adminUserMapper,
            UserBanService userBanService
    ) {
        this.userRepo = userRepo;
        this.adminUserMapper = adminUserMapper;
        this.userBanService = userBanService;
    }

    @Transactional(readOnly = true)
    public List<AdminUserResponseDto> getUsers(
            String query,
            UserRole role
    ) {
        List<User> users;

        boolean hasQuery = query != null && !query.isBlank();

        if (hasQuery && role != null) {
            users = userRepo
                    .findByUsernameContainingIgnoreCaseAndRoleOrderByCreatedAtDesc(
                            query.trim(),
                            role
                    );
        } else if (hasQuery) {
            users = userRepo
                    .findByUsernameContainingIgnoreCaseOrderByCreatedAtDesc(
                            query.trim()
                    );
        } else if (role != null) {
            users = userRepo
                    .findByRoleOrderByCreatedAtDesc(role);
        } else {
            users = userRepo.findAllByOrderByCreatedAtDesc();
        }

        return users.stream()
                .map(user -> adminUserMapper.toDto(user, userBanService.isBanned(user.getId())))
                .toList();
    }

    @Transactional(readOnly = true)
    public AdminUserResponseDto getUser(Long id) {
        User user = userRepo.findById(id)
                .orElseThrow(UserNotFoundException::new);

        return adminUserMapper.toDto(user, userBanService.isBanned(user.getId()));
    }
}