package com.klef.ms.sdp.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class DuplicateSubmissionException extends RuntimeException {

    public DuplicateSubmissionException(String message) {
        super(message);
    }

    public DuplicateSubmissionException(Long examId, Long studentId) {
        super("Student ID " + studentId + " has already submitted answers for Exam ID " + examId);
    }
}