package com.klef.soa.exception;

/**
 * Custom Exception thrown when an Exam is not found.
 */
public class ExamNotFoundException extends RuntimeException {

    public ExamNotFoundException(String message) {
        super(message);
    }
}
