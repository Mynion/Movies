package org.mynion.movies.exception;

import jakarta.validation.ConstraintViolationException;
import org.springframework.security.authentication.LockedException;
import org.mynion.movies.dto.ApiErrorDto;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({UserAlreadyBannedException.class, UserNotBannedException.class})
    public ResponseEntity<ApiErrorDto> handleBanConflict(RuntimeException ex) {
        return buildError(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(AdminBanException.class)
    public ResponseEntity<ApiErrorDto> handleAdminBan(AdminBanException ex) {
        return buildError(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(InvalidBanExpirationException.class)
    public ResponseEntity<ApiErrorDto> handleInvalidBanExpiration(InvalidBanExpirationException ex) {
        return buildError(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(LockedException.class)
    public ResponseEntity<ApiErrorDto> handleLockedAccount(LockedException ex) {
        return buildError(HttpStatus.FORBIDDEN, "Twoje konto zostało zablokowane.");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorDto> handleValidation(
            MethodArgumentNotValidException ex
    ) {
        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("Nieprawidłowe dane żądania.");

        return buildError(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<ApiErrorDto> handleUserAlreadyExists(
            UserAlreadyExistsException ex
    ) {
        return buildError(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiErrorDto> handleAuthentication(
            AuthenticationException ex
    ) {
        return buildError(
                HttpStatus.UNAUTHORIZED,
                "Nieprawidłowa nazwa użytkownika lub hasło."
        );
    }

    @ExceptionHandler(HttpClientErrorException.NotFound.class)
    public ResponseEntity<ApiErrorDto> handleNotFound(
            HttpClientErrorException.NotFound ex
    ) {
        return buildError(
                HttpStatus.NOT_FOUND,
                "Nie znaleziono wskazanej produkcji, sezonu lub odcinka."
        );
    }

    @ExceptionHandler(RestClientException.class)
    public ResponseEntity<ApiErrorDto> handleTmdbError(
            RestClientException ex
    ) {
        return buildError(
                HttpStatus.BAD_GATEWAY,
                "Nie udało się pobrać danych z TMDB."
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiErrorDto> handleConstraintViolation(
            ConstraintViolationException ex
    ) {
        String message = ex.getConstraintViolations()
                .stream()
                .map(violation ->
                        violation.getPropertyPath() + ": "
                                + violation.getMessage())
                .findFirst()
                .orElse("Nieprawidłowe parametry żądania.");

        return buildError(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiErrorDto> handleTypeMismatch(
            MethodArgumentTypeMismatchException ex
    ) {
        return buildError(
                HttpStatus.BAD_REQUEST,
                "Nieprawidłowa wartość parametru: " + ex.getName()
        );
    }

    @ExceptionHandler(RatingAlreadyExistsException.class)
    public ResponseEntity<ApiErrorDto> handleRatingAlreadyExists(
            RatingAlreadyExistsException ex
    ) {
        return buildError(HttpStatus.CONFLICT, ex.getMessage());
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiErrorDto> handleIllegalArgument(
            IllegalArgumentException ex
    ) {
        return buildError(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }

    private ResponseEntity<ApiErrorDto> buildError(
            HttpStatus status,
            String message
    ) {
        return ResponseEntity.status(status)
                .body(new ApiErrorDto(status.value(), message));
    }

    @ExceptionHandler(RatingNotFoundException.class)
    public ResponseEntity<ApiErrorDto> handleRatingNotFound(
            RatingNotFoundException ex
    ) {
        return buildError(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(RatingAccessDeniedException.class)
    public ResponseEntity<ApiErrorDto> handleRatingAccessDenied(
            RatingAccessDeniedException ex
    ) {
        return buildError(HttpStatus.FORBIDDEN, ex.getMessage());
    }

    @ExceptionHandler(ReviewAlreadyExistsException.class)
    public ResponseEntity<ApiErrorDto> handleReviewAlreadyExists(
            ReviewAlreadyExistsException ex
    ) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ApiErrorDto(409, ex.getMessage()));
    }

    @ExceptionHandler(ReviewNotFoundException.class)
    public ResponseEntity<ApiErrorDto> handleReviewNotFound(
            ReviewNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorDto(404, ex.getMessage()));
    }

    @ExceptionHandler(ReviewAccessDeniedException.class)
    public ResponseEntity<ApiErrorDto> handleReviewAccessDenied(
            ReviewAccessDeniedException ex
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiErrorDto(403, ex.getMessage()));
    }

    @ExceptionHandler(InvalidMediaItemException.class)
    public ResponseEntity<ApiErrorDto> handleInvalidMediaItem(
            InvalidMediaItemException ex
    ) {
        return ResponseEntity.badRequest()
                .body(new ApiErrorDto(400, ex.getMessage()));
    }

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<ApiErrorDto> handleUserNotFound(
            UserNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorDto(404, ex.getMessage()));
    }

    @ExceptionHandler(WatchHistoryNotFoundException.class)
    public ResponseEntity<ApiErrorDto> handleWatchHistoryNotFound(
            WatchHistoryNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorDto(404, ex.getMessage()));
    }

    @ExceptionHandler(WatchHistoryAccessDeniedException.class)
    public ResponseEntity<ApiErrorDto> handleWatchHistoryAccessDenied(
            WatchHistoryAccessDeniedException ex
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiErrorDto(403, ex.getMessage()));
    }

    @ExceptionHandler(MediaListNotFoundException.class)
    public ResponseEntity<ApiErrorDto> handleMediaListNotFound(
            MediaListNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorDto(404, ex.getMessage()));
    }

    @ExceptionHandler(MediaListAccessDeniedException.class)
    public ResponseEntity<ApiErrorDto> handleMediaListAccessDenied(
            MediaListAccessDeniedException ex
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiErrorDto(403, ex.getMessage()));
    }

    @ExceptionHandler(MediaItemNotFoundException.class)
    public ResponseEntity<ApiErrorDto> handleMediaItemNotFound(
            MediaItemNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorDto(404, ex.getMessage()));
    }

    @ExceptionHandler(CommentNotFoundException.class)
    public ResponseEntity<ApiErrorDto> handleCommentNotFound(
            CommentNotFoundException ex
    ) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ApiErrorDto(404, ex.getMessage()));
    }

    @ExceptionHandler(CommentAccessDeniedException.class)
    public ResponseEntity<ApiErrorDto> handleCommentAccessDenied(
            CommentAccessDeniedException     ex
    ) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body(new ApiErrorDto(403, ex.getMessage()));
    }

    @ExceptionHandler(ReportAlreadyExistsException.class)
    public ResponseEntity<ApiErrorDto> handleReportAlreadyExists(
            ReportAlreadyExistsException ex
    ) {
        HttpStatus status = HttpStatus.CONFLICT;

        return ResponseEntity.status(status)
                .body(new ApiErrorDto(status.value(), ex.getMessage()));
    }

    @ExceptionHandler(SelfReportException.class)
    public ResponseEntity<ApiErrorDto> handleSelfReport(
            SelfReportException ex
    ) {
        HttpStatus status = HttpStatus.FORBIDDEN;

        return ResponseEntity.status(status)
                .body(new ApiErrorDto(status.value(), ex.getMessage()));
    }

    @ExceptionHandler(ReportNotFoundException.class)
    public ResponseEntity<ApiErrorDto> handleReportNotFound(
            ReportNotFoundException ex
    ) {
        HttpStatus status = HttpStatus.NOT_FOUND;

        return ResponseEntity.status(status)
                .body(new ApiErrorDto(status.value(), ex.getMessage()));
    }

    @ExceptionHandler(InvalidReportStatusException.class)
    public ResponseEntity<ApiErrorDto> handleInvalidReportStatus(
            InvalidReportStatusException ex
    ) {
        HttpStatus status = HttpStatus.BAD_REQUEST;

        return ResponseEntity.status(status)
                .body(new ApiErrorDto(status.value(), ex.getMessage()));
    }

    @ExceptionHandler(ReportAlreadyResolvedException.class)
    public ResponseEntity<ApiErrorDto> handleReportAlreadyResolved(
            ReportAlreadyResolvedException ex
    ) {
        HttpStatus status = HttpStatus.CONFLICT;

        return ResponseEntity.status(status)
                .body(new ApiErrorDto(status.value(), ex.getMessage()));
    }
}
