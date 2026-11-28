package com.klef.ms.sdp.dto;



import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubmissionRequest {

    @NotNull(message = "Exam ID must not be null")
    private Long examId;

    @NotNull(message = "Student ID must not be null")
    private Long studentId;

    private List<String> answers;

    private Map<Long, String> questionAnswers;

}

