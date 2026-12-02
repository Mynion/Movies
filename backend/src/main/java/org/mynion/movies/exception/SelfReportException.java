package org.mynion.movies.exception;

public class SelfReportException extends RuntimeException {

    public SelfReportException() {
        super("Nie możesz zgłosić własnej recenzji.");
    }
}