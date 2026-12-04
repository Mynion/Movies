package org.mynion.movies.mapper;

import org.mynion.movies.dto.report.ReportResponseDto;
import org.mynion.movies.entity.Report;
import org.springframework.stereotype.Component;
import org.mynion.movies.dto.report.AdminReportResponseDto;
import org.mynion.movies.entity.Review;
@Component
public class ReportMapper {

    public ReportResponseDto toDto(Report report) {
        return new ReportResponseDto(
                report.getId(),
                report.getReview().getId(),
                report.getUser().getId(),
                report.getUser().getUsername(),
                report.getContent(),
                report.getStatus(),
                report.getCreatedAt()
        );
    }

    public AdminReportResponseDto toAdminDto(Report report) {

        Review review = report.getReview();

        return new AdminReportResponseDto(
                report.getId(),
                report.getUser().getId(),
                report.getUser().getUsername(),
                report.getContent(),
                report.getStatus(),
                report.getCreatedAt(),

                review.getId(),
                review.getTitle(),
                review.getContent(),

                review.getUser().getId(),
                review.getUser().getUsername(),

                review.getMediaItem().getId(),
                review.getMediaItem().getTitle()
        );
    }
}