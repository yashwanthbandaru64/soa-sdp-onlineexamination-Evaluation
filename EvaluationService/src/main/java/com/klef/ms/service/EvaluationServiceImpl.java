package com.klef.ms.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.klef.ms.dto.EvaluationRequest;
import com.klef.ms.dto.EvaluationResponse;
import com.klef.ms.entity.Evaluation;
import com.klef.ms.repository.EvaluationRepository;

@Service
public class EvaluationServiceImpl implements EvaluationService {

    @Autowired
    private EvaluationRepository repository;

    @Override
    public EvaluationResponse addEvaluation(EvaluationRequest request) {
        Evaluation evaluation = Evaluation.builder()
                .submissionId(request.getSubmissionId())
                .score(request.getScore())
                .resultStatus(request.getResultStatus())
                .build();

        Evaluation saved = repository.save(evaluation);
        return mapToResponse(saved);
    }

    @Override
    public EvaluationResponse getEvaluationById(Long evaluationId) {
        Evaluation evaluation = repository.findById(evaluationId)
                .orElseThrow(() -> new RuntimeException("Evaluation not found"));

        return mapToResponse(evaluation);
    }

    @Override
    public List<EvaluationResponse> getAllEvaluations() {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public EvaluationResponse updateEvaluation(Long evaluationId, EvaluationRequest request) {
        Evaluation evaluation = repository.findById(evaluationId)
                .orElseThrow(() -> new RuntimeException("Evaluation not found"));

        evaluation.setSubmissionId(request.getSubmissionId());
        evaluation.setScore(request.getScore());
        evaluation.setResultStatus(request.getResultStatus());

        Evaluation updated = repository.save(evaluation);
        return mapToResponse(updated);
    }

    @Override
    public void deleteEvaluation(Long evaluationId) {
        Evaluation evaluation = repository.findById(evaluationId)
                .orElseThrow(() -> new RuntimeException("Evaluation not found"));

        repository.delete(evaluation);
    }

    private EvaluationResponse mapToResponse(Evaluation evaluation) {
        return EvaluationResponse.builder()
                .evaluationId(evaluation.getEvaluationId())
                .submissionId(evaluation.getSubmissionId())
                .score(evaluation.getScore())
                .resultStatus(evaluation.getResultStatus())
                .build();
    }
}