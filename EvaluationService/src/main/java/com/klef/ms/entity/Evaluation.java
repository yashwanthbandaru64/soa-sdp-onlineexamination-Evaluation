package com.klef.ms.entity;

import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "evaluations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Evaluation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long evaluationId;

    @Column(nullable = false, unique = true)
    private Long submissionId;

    private Long examId;

    private Long studentId;

    @Column(nullable = false)
    private Double score;

    private Double totalMarks;

    private Double percentage;

    private Integer correctAnswers;

    private Integer totalQuestions;

    @Column(nullable = false)
    private String resultStatus;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime evaluatedAt;
}
