package org.mynion.movies.exception;

public class UserAlreadyBannedException extends RuntimeException {
    public UserAlreadyBannedException() {
        super("Użytkownik jest już zablokowany.");
    }
}
