package org.mynion.movies.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.mynion.movies.dto.comment.CommentRequestDto;
import org.mynion.movies.dto.comment.CommentResponseDto;
import org.mynion.movies.entity.User;
import org.mynion.movies.exception.UserNotFoundException;
import org.mynion.movies.repository.UserRepo;
import org.mynion.movies.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
public class CommentController {

    private final CommentService commentService;
    private final UserRepo userRepo;

    public CommentController(
            CommentService commentService,
            UserRepo userRepo
    ) {
        this.commentService = commentService;
        this.userRepo = userRepo;
    }

    @GetMapping("/reviews/{id}/comments")
    public List<CommentResponseDto> getComments(
            @PathVariable @Positive Long id
    ) {
        return commentService.getComments(id);
    }

    @PostMapping("/reviews/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponseDto createComment(
            @PathVariable @Positive Long id,
            @Valid @RequestBody CommentRequestDto request,
            Authentication authentication
    ) {
        return commentService.createComment(
                id,
                getCurrentUserId(authentication),
                request
        );
    }

    @PutMapping("/comments/{id}")
    public CommentResponseDto updateComment(
            @PathVariable @Positive Long id,
            @Valid @RequestBody CommentRequestDto request,
            Authentication authentication
    ) {
        return commentService.updateComment(
                id,
                getCurrentUserId(authentication),
                request
        );
    }

    @DeleteMapping("/comments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(
            @PathVariable @Positive Long id,
            Authentication authentication
    ) {
        commentService.deleteComment(
                id,
                getCurrentUserId(authentication)
        );
    }

    private Long getCurrentUserId(Authentication authentication) {
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AccessDeniedException(
                    "Wymagane jest zalogowanie."
            );
        }

        User user = userRepo.findByUsername(authentication.getName())
                .orElseThrow(UserNotFoundException::new);

        return user.getId();
    }
}