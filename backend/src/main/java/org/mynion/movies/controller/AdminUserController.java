package org.mynion.movies.controller;

import jakarta.validation.constraints.Positive;
import jakarta.validation.Valid;
import org.mynion.movies.dto.admin.BanUserRequestDto;
import org.mynion.movies.dto.admin.UserBanResponseDto;
import org.mynion.movies.exception.UserNotFoundException;
import org.mynion.movies.repository.UserRepo;
import org.mynion.movies.service.UserBanService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.mynion.movies.dto.admin.AdminUserResponseDto;
import org.mynion.movies.enums.UserRole;
import org.mynion.movies.service.AdminUserService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@Validated
public class AdminUserController {

    private final AdminUserService adminUserService;
    private final UserBanService userBanService;
    private final UserRepo userRepo;

    public AdminUserController(
            AdminUserService adminUserService,
            UserBanService userBanService,
            UserRepo userRepo
    ) {
        this.adminUserService = adminUserService;
        this.userBanService = userBanService;
        this.userRepo = userRepo;
    }

    @GetMapping
    public List<AdminUserResponseDto> getUsers(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) UserRole role
    ) {
        return adminUserService.getUsers(query, role);
    }

    @GetMapping("/{id}")
    public AdminUserResponseDto getUser(
            @PathVariable @Positive Long id
    ) {
        return adminUserService.getUser(id);
    }

    @PostMapping("/{id}/ban")
    @ResponseStatus(HttpStatus.CREATED)
    public UserBanResponseDto banUser(@PathVariable @Positive Long id,
            @Valid @RequestBody BanUserRequestDto request, Authentication authentication) {
        return userBanService.banUser(id, getAdminId(authentication), request);
    }

    @DeleteMapping("/{id}/ban")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unbanUser(@PathVariable @Positive Long id, Authentication authentication) {
        userBanService.unbanUser(id, getAdminId(authentication));
    }

    @GetMapping("/{id}/bans")
    public List<UserBanResponseDto> getBanHistory(@PathVariable @Positive Long id) {
        return userBanService.getBanHistory(id);
    }

    private Long getAdminId(Authentication authentication) {
        return userRepo.findByUsername(authentication.getName())
                .orElseThrow(UserNotFoundException::new).getId();
    }
}