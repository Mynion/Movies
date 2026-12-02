package org.mynion.movies.dto.report;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ReportRequestDto(

        @NotBlank(message = "Powód zgłoszenia nie może być pusty.")
        @Size(
                max = 1000,
                message = "Powód zgłoszenia może zawierać maksymalnie 1000 znaków."
        )
        String content
) {
}