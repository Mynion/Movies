package org.mynion.movies.service;

import org.mynion.movies.dto.report.ReportRequestDto;
import org.mynion.movies.dto.report.ReportResponseDto;
import org.mynion.movies.entity.Report;
import org.mynion.movies.entity.Review;
import org.mynion.movies.entity.User;
import org.mynion.movies.enums.ReportStatus;
import org.mynion.movies.enums.Visibility;
import org.mynion.movies.exception.ReportAlreadyExistsException;
import org.mynion.movies.exception.ReviewNotFoundException;
import org.mynion.movies.exception.SelfReportException;
import org.mynion.movies.exception.UserNotFoundException;
import org.mynion.movies.mapper.ReportMapper;
import org.mynion.movies.repository.ReportRepository;
import org.mynion.movies.repository.ReviewRepository;
import org.mynion.movies.repository.UserRepo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private final ReportRepository reportRepository;
    private final ReviewRepository reviewRepository;
    private final UserRepo userRepo;
    private final ReportMapper reportMapper;

    public ReportService(
            ReportRepository reportRepository,
            ReviewRepository reviewRepository,
            UserRepo userRepo,
            ReportMapper reportMapper
    ) {
        this.reportRepository = reportRepository;
        this.reviewRepository = reviewRepository;
        this.userRepo = userRepo;
        this.reportMapper = reportMapper;
    }

    @Transactional
    public ReportResponseDto createReport(
            Long reviewId,
            Long userId,
            ReportRequestDto request
    ) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(ReviewNotFoundException::new);

        if (review.getVisibility() != Visibility.PUBLIC) {
            throw new ReviewNotFoundException();
        }

        if (review.getUser().getId().equals(userId)) {
            throw new SelfReportException();
        }

        if (reportRepository.existsByUserIdAndReviewId(userId, reviewId)) {
            throw new ReportAlreadyExistsException();
        }

        User user = userRepo.findById(userId)
                .orElseThrow(UserNotFoundException::new);

        Report report = new Report();
        report.setUser(user);
        report.setReview(review);
        report.setContent(request.content().trim());
        report.setStatus(ReportStatus.PENDING);

        Report saved = reportRepository.saveAndFlush(report);

        return reportMapper.toDto(saved);
    }
}