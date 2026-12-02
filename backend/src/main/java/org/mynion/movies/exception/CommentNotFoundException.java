package org.mynion.movies.exception;

public class CommentNotFoundException extends RuntimeException {

    public CommentNotFoundException() {
        super("Nie znaleziono komentarza.");
    }
}