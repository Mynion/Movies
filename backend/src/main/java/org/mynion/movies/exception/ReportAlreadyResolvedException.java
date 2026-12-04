package org.mynion.movies.exception;

public class ReportAlreadyResolvedException extends RuntimeException {

    public ReportAlreadyResolvedException() {
        super("Zgłoszenie zostało już rozpatrzone.");
    }
}