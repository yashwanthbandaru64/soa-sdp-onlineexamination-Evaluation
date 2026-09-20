package com.klef.ms.sdp.dto;



import java.time.LocalDateTime;

import com.klef.ms.sdp.entity.SubmissionStatus;



/**
 * Clean API Response DTO for Submissions.
 * Exposes submission answers directly as a String.
 */
public class SubmissionResponse {

    private Long submissionId;
    private Long examId;
    private Long studentId;
    private String answers;
    private LocalDateTime submittedAt;
    private SubmissionStatus status;

    public SubmissionResponse() {
    }

    public SubmissionResponse(Long submissionId, Long examId, Long studentId, String answers, LocalDateTime submittedAt, SubmissionStatus status) {
        this.submissionId = submissionId;
        this.examId = examId;
        this.studentId = studentId;
        this.answers = answers;
        this.submittedAt = submittedAt;
        this.status = status;
    }

    public Long getSubmissionId() {
        return submissionId;
    }

    public void setSubmissionId(Long submissionId) {
        this.submissionId = submissionId;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    public String getAnswers() {
        return answers;
    }

    public void setAnswers(String answers) {
        this.answers = answers;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public void setStatus(SubmissionStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "SubmissionResponse{" +
                "submissionId=" + submissionId +
                ", examId=" + examId +
                ", studentId=" + studentId +
                ", answers='" + answers + '\'' +
                ", submittedAt=" + submittedAt +
                ", status=" + status +
                '}';
    }
}
