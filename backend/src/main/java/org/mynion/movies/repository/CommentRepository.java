package org.mynion.movies.repository;

import org.mynion.movies.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository
        extends JpaRepository<Comment, Long> {

    List<Comment> findByReviewIdOrderByCreatedAtAsc(Long reviewId);

    long countByReviewId(Long reviewId);
}