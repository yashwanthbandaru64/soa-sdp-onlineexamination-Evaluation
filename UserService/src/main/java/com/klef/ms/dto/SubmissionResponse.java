package com.klef.ms.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.klef.ms.entity.SubmissionStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionResponse {

    private Long submissionId;
    private Long examId;
    private Long studentId;
    private List<String> answers;
    private LocalDateTime submittedAt;
    private SubmissionStatus status;
}
