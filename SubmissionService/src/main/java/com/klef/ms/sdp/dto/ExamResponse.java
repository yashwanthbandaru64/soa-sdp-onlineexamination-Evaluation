package com.klef.ms.sdp.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.klef.ms.sdp.entity.ExamStatus;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExamResponse {
	    private Long examId;
	    private String title;
	    private String description;
	    private Integer duration;
	    private Double totalMarks;
	    private ExamStatus status;
	    private LocalDateTime createdAt;
	    private LocalDateTime updatedAt;
	    private List<QuestionResponse> questions;

}
