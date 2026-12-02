package org.mynion.movies.repository;

import org.mynion.movies.entity.Report;
import org.mynion.movies.enums.ReportStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<Report, Long> {

    boolean existsByUserIdAndReviewId(Long userId, Long reviewId);

    List<Report> findAllByOrderByCreatedAtDesc();

    List<Report> findByStatusOrderByCreatedAtDesc(ReportStatus status);
}