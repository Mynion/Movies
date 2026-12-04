package org.mynion.movies.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.mynion.movies.dto.report.AdminReportResponseDto;
import org.mynion.movies.dto.report.UpdateReportStatusRequestDto;
import org.mynion.movies.enums.ReportStatus;
import org.mynion.movies.service.ReportService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/reports")
@Validated
public class AdminReportController {

    private final ReportService reportService;

    public AdminReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public List<AdminReportResponseDto> getReports(
            @RequestParam(required = false) ReportStatus status
    ) {
        return reportService.getReports(status);
    }

    @GetMapping("/{id}")
    public AdminReportResponseDto getReport(
            @PathVariable @Positive Long id
    ) {
        return reportService.getReport(id);
    }

    @PatchMapping("/{id}/status")
    public AdminReportResponseDto updateReportStatus(
            @PathVariable @Positive Long id,
            @Valid @RequestBody UpdateReportStatusRequestDto request
    ) {
        return reportService.updateReportStatus(id, request);
    }
}