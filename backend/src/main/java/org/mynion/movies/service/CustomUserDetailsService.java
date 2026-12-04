package org.mynion.movies.service;

import org.mynion.movies.entity.User;
import org.mynion.movies.repository.UserRepo;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepo userRepo;
    private final UserBanService userBanService;

    public CustomUserDetailsService(UserRepo userRepo, UserBanService userBanService) {
        this.userRepo = userRepo;
        this.userBanService = userBanService;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        User user = userRepo.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found"));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getUsername())
                .password(user.getPasswordHash())
                .roles(user.getRole().name())
                .accountLocked(userBanService.isBanned(user.getId()))
                .build();
    }
}