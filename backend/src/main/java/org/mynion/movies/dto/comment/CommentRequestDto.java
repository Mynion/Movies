package org.mynion.movies.dto.comment;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CommentRequestDto(

        @NotBlank(message = "Treść komentarza nie może być pusta.")
        @Size(
                max = 2000,
                message = "Komentarz może zawierać maksymalnie 2000 znaków."
        )
        String content
) {
}