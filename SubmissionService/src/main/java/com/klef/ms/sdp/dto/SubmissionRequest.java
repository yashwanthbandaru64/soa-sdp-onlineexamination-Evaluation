package com.klef.ms.sdp.dto;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Data Transfer Object for creating or updating exam submissions.
 * Stores submission answers directly as a String attribute.
 */
public class SubmissionRequest {

    @NotNull(message = "Exam ID must not be null")
    private Long examId;

    @NotBlank(message = "Answers must not be blank")
    private String answers;

    @NotNull(message = "Student ID must not be null")
    private Long studentId;

    public SubmissionRequest() {
    }

    public SubmissionRequest(Long examId, String answers) {
        this.examId = examId;
        this.answers = answers;
    }

    public SubmissionRequest(Long examId, String answers, Long studentId) {
        this.examId = examId;
        this.answers = answers;
        this.studentId = studentId;
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public String getAnswers() {
        return answers;
    }

    public void setAnswers(String answers) {
        this.answers = answers;
    }

    public Long getStudentId() {
        return studentId;
    }

    public void setStudentId(Long studentId) {
        this.studentId = studentId;
    }

    @Override
    public String toString() {
        return "SubmissionRequest{" +
                "examId=" + examId +
                ", answers='" + answers + '\'' +
                ", studentId=" + studentId +
                '}';
    }
}
