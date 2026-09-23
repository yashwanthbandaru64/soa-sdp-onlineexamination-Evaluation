package com.klef.ms.sdp.exception;


import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class SubmissionNotFoundException extends RuntimeException {

    public SubmissionNotFoundException(Long submissionId) {
        super("Submission not found with ID: " + submissionId);
    }
}
