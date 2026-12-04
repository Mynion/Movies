package org.mynion.movies.repository;

import org.mynion.movies.entity.UserBan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;

public interface UserBanRepository extends JpaRepository<UserBan, Long> {
    @Query("""
            SELECT b FROM UserBan b WHERE b.user.id = :userId
            AND b.revokedAt IS NULL
            AND (b.expiresAt IS NULL OR b.expiresAt > :now)
            ORDER BY b.createdAt DESC
            """)
    List<UserBan> findActiveBans(@Param("userId") Long userId, @Param("now") Instant now);

    List<UserBan> findByUserIdOrderByCreatedAtDesc(Long userId);
}
