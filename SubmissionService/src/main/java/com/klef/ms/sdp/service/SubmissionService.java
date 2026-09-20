package com.klef.ms.sdp.service;

import java.util.List;

import com.klef.ms.sdp.dto.SubmissionRequest;
import com.klef.ms.sdp.dto.SubmissionResponse;

public interface SubmissionService 
{
    SubmissionResponse createSubmission(SubmissionRequest request);

    SubmissionResponse createSubmission(SubmissionRequest request, Long studentId);

    List<SubmissionResponse> getAllSubmissions();

    SubmissionResponse getSubmissionById(Long submissionId);

    SubmissionResponse updateSubmission(Long submissionId, SubmissionRequest request);

    void deleteSubmission(Long submissionId);

    List<SubmissionResponse> getSubmissionsByStudent(Long studentId);

    List<SubmissionResponse> getSubmissionsByExam(Long examId);
}

