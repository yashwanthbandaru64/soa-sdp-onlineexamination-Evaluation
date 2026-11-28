package com.klef.ms.service;

import java.util.List;

import com.klef.ms.dto.EvaluationRequest;
import com.klef.ms.dto.EvaluationResponse;

public interface EvaluationService {

    EvaluationResponse evaluateSubmission(Long submissionId);

    EvaluationResponse addEvaluation(EvaluationRequest request);

    EvaluationResponse getEvaluationById(Long evaluationId);

    EvaluationResponse getEvaluationBySubmissionId(Long submissionId);

    List<EvaluationResponse> getEvaluationsByStudentId(Long studentId);

    List<EvaluationResponse> getEvaluationsByExamId(Long examId);

    List<EvaluationResponse> getAllEvaluations();

    EvaluationResponse updateEvaluation(Long evaluationId, EvaluationRequest request);

    void deleteEvaluation(Long evaluationId);
}
