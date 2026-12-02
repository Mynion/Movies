package org.mynion.movies.controller;

import jakarta.validation.constraints.Positive;
import org.mynion.movies.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/comments")
@Validated
public class AdminCommentController {

    private final CommentService commentService;

    public AdminCommentController(
            CommentService commentService
    ) {
        this.commentService = commentService;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteComment(
            @PathVariable @Positive Long id
    ) {
        commentService.deleteCommentAsAdmin(id);
    }
}