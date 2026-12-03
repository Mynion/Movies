package org.mynion.movies.controller;

import jakarta.validation.constraints.Positive;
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

    public AdminUserController(
            AdminUserService adminUserService
    ) {
        this.adminUserService = adminUserService;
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
}