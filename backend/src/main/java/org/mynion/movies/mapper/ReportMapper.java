package org.mynion.movies.mapper;

import org.mynion.movies.dto.report.ReportResponseDto;
import org.mynion.movies.entity.Report;
import org.springframework.stereotype.Component;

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
}