package com.klef.ms.sdp.entity;
/**
 * Represents the status lifecycle of an exam submission.
 * SUBMITTED: Initial state after a student submits their exam answers.
 * EVALUATED: Updated state after the Evaluation Service completes automatic grading.
 * CANCELLED: State if the submission is invalidated or cancelled by an administrator.
 */
public enum SubmissionStatus {
    SUBMITTED,
    EVALUATED,
    CANCELLED
}
