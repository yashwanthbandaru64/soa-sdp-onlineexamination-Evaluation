package com.klef.ms.dto;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EvaluationResponse {

    private Long evaluationId;
    private Long submissionId;
    private Long examId;
    private Long studentId;
    private Double score;
    private Double totalMarks;
    private Double percentage;
    private Integer correctAnswers;
    private Integer totalQuestions;
    private String resultStatus;
    private LocalDateTime evaluatedAt;
}
