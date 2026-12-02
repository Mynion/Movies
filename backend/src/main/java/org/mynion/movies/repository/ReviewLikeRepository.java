package org.mynion.movies.repository;

import org.mynion.movies.entity.ReviewLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewLikeRepository
        extends JpaRepository<ReviewLike, Long> {

    long countByReviewId(Long reviewId);

    boolean existsByReviewIdAndUserId(
            Long reviewId,
            Long userId
    );

    void deleteByReviewIdAndUserId(
            Long reviewId,
            Long userId
    );

    @Modifying
    @Query(value = """
            INSERT INTO review_likes (
                fk1_review_id,
                fk2_user_id
            )
            VALUES (:reviewId, :userId)
            ON CONFLICT (fk1_review_id, fk2_user_id)
            DO NOTHING
            """, nativeQuery = true)
    void addLike(
            @Param("reviewId") Long reviewId,
            @Param("userId") Long userId
    );
}