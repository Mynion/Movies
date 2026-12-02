package org.mynion.movies.exception;

public class CommentAccessDeniedException extends RuntimeException {

    public CommentAccessDeniedException() {
        super("Nie masz uprawnień do modyfikacji tego komentarza.");
    }
}