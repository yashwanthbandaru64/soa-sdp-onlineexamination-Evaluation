package com.klef.ms.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

@Data
public class EvaluationRequest 
{
    @NotNull(message = "Submission ID is required")
    private Long submissionId;

    @NotNull(message = "Score is required")
    @PositiveOrZero(message = "Score must be zero or positive")
    private Double score;

    @NotNull(message = "Result status is required")
    private String resultStatus;
}