package org.mynion.movies.exception;

public class InvalidBanExpirationException extends RuntimeException {
    public InvalidBanExpirationException() {
        super("Data wygaśnięcia musi być w przyszłości.");
    }
}
