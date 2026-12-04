package org.mynion.movies.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mynion.movies.entity.User;
import org.mynion.movies.repository.UserRepo;
import org.mynion.movies.service.UserBanService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

public class UserBanFilter extends OncePerRequestFilter {
    private final UserRepo userRepo;
    private final UserBanService userBanService;

    public UserBanFilter(UserRepo userRepo, UserBanService userBanService) {
        this.userRepo = userRepo;
        this.userBanService = userBanService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            User user = userRepo.findByUsername(authentication.getName()).orElse(null);
            if (user != null && userBanService.isBanned(user.getId())) {
                SecurityContextHolder.clearContext();
                HttpSession session = request.getSession(false);
                if (session != null) session.invalidate();
                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json");
                response.setCharacterEncoding("UTF-8");
                response.getWriter().write("""
                        {"status": 403, "message": "Twoje konto zostało zablokowane."}
                        """);
                return;
            }
        }
        filterChain.doFilter(request, response);
    }
}
