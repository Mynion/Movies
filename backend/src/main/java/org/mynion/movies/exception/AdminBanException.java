package org.mynion.movies.exception;

public class AdminBanException extends RuntimeException {
    public AdminBanException() {
        super("Nie można zablokować administratora.");
    }
}
