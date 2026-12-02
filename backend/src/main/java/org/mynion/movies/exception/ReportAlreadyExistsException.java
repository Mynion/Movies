package org.mynion.movies.exception;

public class ReportAlreadyExistsException extends RuntimeException {

    public ReportAlreadyExistsException() {
        super("Ta recenzja została już przez Ciebie zgłoszona.");
    }
}