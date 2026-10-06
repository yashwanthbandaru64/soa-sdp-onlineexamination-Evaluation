package com.klef.ms.sdp.dto;



import java.util.List;

import jakarta.validation.constraints.NotEmpty;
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

    @NotEmpty(message = "Answers list must not be empty")
    private List<String> answers;

}

