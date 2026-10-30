package com.klef.ms.sdp.service;



import java.util.List;

import org.springframework.web.bind.annotation.PathVariable;

import com.klef.ms.sdp.dto.ExamResponse;
import com.klef.ms.sdp.dto.SubmissionRequest;
import com.klef.ms.sdp.dto.SubmissionResponse;
import com.klef.ms.sdp.dto.UserResponse;


public interface SubmissionService {

    SubmissionResponse createSubmission(SubmissionRequest request);

    List<SubmissionResponse> getAllSubmissions();

    SubmissionResponse getSubmissionById(Long submissionId);

    SubmissionResponse updateSubmission(Long submissionId, SubmissionRequest request);

    void deleteSubmission(Long submissionId);

    List<SubmissionResponse> getSubmissionsByStudent(Long studentId);

    List<SubmissionResponse> getSubmissionsByExam(Long examId);
}
