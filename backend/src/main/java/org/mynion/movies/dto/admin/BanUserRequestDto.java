package org.mynion.movies.dto.admin;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;

public record BanUserRequestDto(
        @NotBlank(message = "Powód blokady jest wymagany.")
        @Size(max = 1000, message = "Powód blokady jest za długi.")
        String reason,
        @Future(message = "Data wygaśnięcia musi być w przyszłości.")
        Instant expiresAt
) {}
