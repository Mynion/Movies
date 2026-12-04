package org.mynion.movies.exception;

public class InvalidReportStatusException extends RuntimeException {

    public InvalidReportStatusException() {
        super("Zgłoszenie można zaakceptować lub odrzucić.");
    }
}