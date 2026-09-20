package com.klef.ms.sdp.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Exception thrown when a requested submission entity is not found in the database.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class SubmissionNotFoundException extends RuntimeException {

    public SubmissionNotFoundException(String message) {
        super(message);
    }

    public SubmissionNotFoundException(Long submissionId) {
        super("Submission not found with ID: " + submissionId);
    }
}
