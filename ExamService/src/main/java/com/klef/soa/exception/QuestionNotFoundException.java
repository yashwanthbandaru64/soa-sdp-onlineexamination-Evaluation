package com.klef.soa.exception;

/**
 * Custom Exception thrown when a Question is not found.
 */
public class QuestionNotFoundException extends RuntimeException {

    public QuestionNotFoundException(String message) {
        super(message);
    }
}
