package org.mynion.movies.service;

import org.mynion.movies.dto.comment.CommentRequestDto;
import org.mynion.movies.dto.comment.CommentResponseDto;
import org.mynion.movies.entity.Comment;
import org.mynion.movies.entity.Review;
import org.mynion.movies.entity.User;
import org.mynion.movies.enums.Visibility;
import org.mynion.movies.exception.CommentAccessDeniedException;
import org.mynion.movies.exception.CommentNotFoundException;
import org.mynion.movies.exception.ReviewNotFoundException;
import org.mynion.movies.exception.UserNotFoundException;
import org.mynion.movies.mapper.CommentMapper;
import org.mynion.movies.repository.CommentRepository;
import org.mynion.movies.repository.ReviewRepository;
import org.mynion.movies.repository.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepo userRepo;
    private final CommentMapper commentMapper;

    public CommentService(
            CommentRepository commentRepository,
            ReviewRepository reviewRepository,
            UserRepo userRepo,
            CommentMapper commentMapper
    ) {
        this.commentRepository = commentRepository;
        this.reviewRepository = reviewRepository;
        this.userRepo = userRepo;
        this.commentMapper = commentMapper;
    }

    @Transactional
    public CommentResponseDto createComment(
            Long reviewId,
            Long userId,
            CommentRequestDto request
    ) {
        Review review = getPublicReview(reviewId);

        User user = userRepo.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        Comment comment = new Comment();
        comment.setReview(review);
        comment.setUser(user);
        comment.setContent(request.content().trim());

        Comment saved = commentRepository.saveAndFlush(comment);

        return commentMapper.toDto(saved);
    }

    @Transactional(readOnly = true)
    public List<CommentResponseDto> getComments(Long reviewId) {
        getPublicReview(reviewId);

        return commentRepository
                .findByReviewIdOrderByCreatedAtAsc(reviewId)
                .stream()
                .map(commentMapper::toDto)
                .toList();
    }

    @Transactional
    public CommentResponseDto updateComment(
            Long commentId,
            Long userId,
            CommentRequestDto request
    ) {
        Comment comment = getPublicComment(commentId);

        validateOwnership(comment, userId);

        comment.setContent(request.content().trim());

        return commentMapper.toDto(comment);
    }

    @Transactional
    public void deleteComment(
            Long commentId,
            Long userId
    ) {
        Comment comment = getPublicComment(commentId);

        validateOwnership(comment, userId);

        commentRepository.delete(comment);
    }

    private Review getPublicReview(Long reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(ReviewNotFoundException::new);

        if (review.getVisibility() != Visibility.PUBLIC) {
            throw new ReviewNotFoundException();
        }

        return review;
    }

    private Comment getPublicComment(Long commentId) {
        Comment comment = commentRepository.findById(commentId)
                .orElseThrow(CommentNotFoundException::new);

        if (comment.getReview().getVisibility() != Visibility.PUBLIC) {
            throw new CommentNotFoundException();
        }

        return comment;
    }

    private void validateOwnership(
            Comment comment,
            Long userId
    ) {
        if (!comment.getUser().getId().equals(userId)) {
            throw new CommentAccessDeniedException();
        }
    }

    @Transactional
    public void deleteCommentAsAdmin(Long id) {
        Comment comment = getPublicComment(id);

        commentRepository.delete(comment);
    }
}