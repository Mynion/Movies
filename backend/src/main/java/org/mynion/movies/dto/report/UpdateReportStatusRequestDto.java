package org.mynion.movies.dto.report;

import jakarta.validation.constraints.NotNull;
import org.mynion.movies.enums.ReportStatus;

public record UpdateReportStatusRequestDto(

        @NotNull(message = "Status zgłoszenia jest wymagany.")
        ReportStatus status

) {
}