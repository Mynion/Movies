package org.mynion.movies.exception;

public class UserNotBannedException extends RuntimeException {
    public UserNotBannedException() {
        super("Użytkownik nie posiada aktywnej blokady.");
    }
}
