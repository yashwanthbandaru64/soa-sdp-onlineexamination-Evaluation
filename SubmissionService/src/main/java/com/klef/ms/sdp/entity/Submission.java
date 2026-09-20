package com.klef.ms.sdp.entity;



import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;


import java.time.LocalDateTime;



/**
 * Entity representing a student's submission for an examination.
 * Stores raw answer mapping as a JSON String in the 'answers' column.
 */
@Entity
@Table(name = "submissions")
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "submission_id")
    private Long submissionId;

    @Column(name = "exam_id", nullable = false)
    private Long examId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Column(name = "answers", columnDefinition = "TEXT", nullable = false)
    private String answers;

   @UpdateTimestamp
    private LocalDateTime submittedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SubmissionStatus status;

    public Submission() {
    }

    public Submission(Long examId, Long studentId, String answers, LocalDateTime submittedAt, SubmissionStatus status) {
        this.examId = examId;
        this.studentId = studentId;
        this.answers = answers;
        this.submittedAt = submittedAt;
        this.status = status;
    }

    public Submission(Long submissionId, Long examId, Long studentId, String answers, LocalDateTime submittedAt, SubmissionStatus status) {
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
        return "Submission{" +
                "submissionId=" + submissionId +
                ", examId=" + examId +
                ", studentId=" + studentId +
                ", answers='" + answers + '\'' +
                ", submittedAt=" + submittedAt +
                ", status=" + status +
                '}';
    }
}
