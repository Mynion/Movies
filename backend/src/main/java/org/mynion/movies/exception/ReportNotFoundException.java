package org.mynion.movies.exception;

public class ReportNotFoundException extends RuntimeException {

    public ReportNotFoundException() {
        super("Nie znaleziono zgłoszenia.");
    }
}