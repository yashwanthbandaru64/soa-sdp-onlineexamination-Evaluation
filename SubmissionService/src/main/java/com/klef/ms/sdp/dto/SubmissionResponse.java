package com.klef.ms.sdp.dto;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import com.klef.ms.sdp.entity.SubmissionStatus;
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
    private Map<Long, String> questionAnswers;
    private LocalDateTime submittedAt;
    private SubmissionStatus status;
}
