package com.klef.ms.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.klef.ms.client.ExamClient;
import com.klef.ms.client.SubmissionClient;
import com.klef.ms.dto.EvaluationRequest;
import com.klef.ms.dto.EvaluationResponse;
import com.klef.ms.dto.ExamResponse;
import com.klef.ms.dto.QuestionResponse;
import com.klef.ms.dto.SubmissionResponse;
import com.klef.ms.entity.Evaluation;
import com.klef.ms.entity.SubmissionStatus;
import com.klef.ms.exception.DuplicateEvaluationException;
import com.klef.ms.exception.EvaluationNotFoundException;
import com.klef.ms.exception.InvalidEvaluationException;
import com.klef.ms.repository.EvaluationRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class EvaluationServiceImpl implements EvaluationService {

    private final EvaluationRepository repository;
    private final SubmissionClient submissionClient;
    private final ExamClient examClient;

    @Value("${evaluation.pass-percentage:40.0}")
    private double passPercentage = 40.0;

    @Override
    public EvaluationResponse evaluateSubmission(Long submissionId) {
        if (repository.existsBySubmissionId(submissionId)) {
            throw new DuplicateEvaluationException("Evaluation already exists for submission id: " + submissionId);
        }

        SubmissionResponse submission = submissionClient.getSubmissionById(submissionId);
        if (submission == null) {
            throw new InvalidEvaluationException("Submission not found for id: " + submissionId);
        }
        if (submission.getStatus() == SubmissionStatus.CANCELLED) {
            throw new InvalidEvaluationException("Cannot evaluate a CANCELLED submission: " + submissionId);
        }

        ExamResponse exam = examClient.getExamWithAnswersById(submission.getExamId());
        if (exam == null || exam.getQuestions() == null || exam.getQuestions().isEmpty()) {
            throw new InvalidEvaluationException("Exam " + submission.getExamId() + " has no questions to evaluate");
        }

        GradingResult grading = gradeSubmission(exam, submission);

        Evaluation evaluation = Evaluation.builder()
                .submissionId(submission.getSubmissionId())
                .examId(exam.getExamId())
                .studentId(submission.getStudentId())
                .score(grading.score())
                .totalMarks(grading.totalMarks())
                .percentage(grading.percentage())
                .correctAnswers(grading.correctAnswers())
                .totalQuestions(grading.totalQuestions())
                .resultStatus(grading.resultStatus())
                .build();

        Evaluation saved = repository.save(evaluation);
        markSubmissionEvaluatedSafely(submissionId);

        return mapToResponse(saved);
    }

    @Override
    public EvaluationResponse addEvaluation(EvaluationRequest request) {
        if (repository.existsBySubmissionId(request.getSubmissionId())) {
            throw new DuplicateEvaluationException(
                    "Evaluation already exists for submission id: " + request.getSubmissionId());
        }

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
                .orElseThrow(() -> new EvaluationNotFoundException("Evaluation not found with id: " + evaluationId));
        return mapToResponse(evaluation);
    }

    @Override
    public EvaluationResponse getEvaluationBySubmissionId(Long submissionId) {
        Evaluation evaluation = repository.findBySubmissionId(submissionId)
                .orElseThrow(() -> new EvaluationNotFoundException(
                        "Evaluation not found for submission id: " + submissionId));
        return mapToResponse(evaluation);
    }

    @Override
    public List<EvaluationResponse> getEvaluationsByStudentId(Long studentId) {
        return repository.findByStudentId(studentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<EvaluationResponse> getEvaluationsByExamId(Long examId) {
        return repository.findByExamId(examId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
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
                .orElseThrow(() -> new EvaluationNotFoundException("Evaluation not found with id: " + evaluationId));

        evaluation.setSubmissionId(request.getSubmissionId());
        evaluation.setScore(request.getScore());
        evaluation.setResultStatus(request.getResultStatus());

        Evaluation updated = repository.save(evaluation);
        return mapToResponse(updated);
    }

    @Override
    public void deleteEvaluation(Long evaluationId) {
        Evaluation evaluation = repository.findById(evaluationId)
                .orElseThrow(() -> new EvaluationNotFoundException("Evaluation not found with id: " + evaluationId));
        repository.delete(evaluation);
    }

    private GradingResult gradeSubmission(ExamResponse exam, SubmissionResponse submission) {
        List<QuestionResponse> orderedQuestions = exam.getQuestions().stream()
                .sorted(Comparator.comparing(QuestionResponse::getQuestionId))
                .collect(Collectors.toList());

        Map<Long, String> questionAnswers = submission.getQuestionAnswers();
        boolean useQuestionIdMap = questionAnswers != null && !questionAnswers.isEmpty();
        List<String> positionalAnswers = submission.getAnswers() != null
                ? submission.getAnswers()
                : Collections.emptyList();

        double earnedScore = 0.0;
        double questionSumMarks = 0.0;
        int correctCount = 0;

        for (int i = 0; i < orderedQuestions.size(); i++) {
            QuestionResponse question = orderedQuestions.get(i);
            double marks = question.getMarks() != null ? question.getMarks() : 0.0;
            questionSumMarks += marks;

            String studentAnswer = useQuestionIdMap
                    ? questionAnswers.get(question.getQuestionId())
                    : (i < positionalAnswers.size() ? positionalAnswers.get(i) : null);

            if (isAnswerCorrect(studentAnswer, question.getCorrectOption())) {
                earnedScore += marks;
                correctCount++;
            }
        }

        double totalMarks = (exam.getTotalMarks() != null && exam.getTotalMarks() > 0)
                ? exam.getTotalMarks()
                : questionSumMarks;

        double percentage = totalMarks > 0
                ? Math.round((earnedScore / totalMarks) * 10000.0) / 100.0
                : 0.0;

        String resultStatus = percentage >= passPercentage ? "PASS" : "FAIL";

        return new GradingResult(
                earnedScore,
                totalMarks,
                percentage,
                correctCount,
                orderedQuestions.size(),
                resultStatus);
    }

    private boolean isAnswerCorrect(String studentAnswer, String correctOption) {
        if (studentAnswer == null || correctOption == null) {
            return false;
        }
        String normalizedStudent = studentAnswer.trim();
        String normalizedCorrect = correctOption.trim();
        return !normalizedStudent.isEmpty() && normalizedStudent.equalsIgnoreCase(normalizedCorrect);
    }

    private void markSubmissionEvaluatedSafely(Long submissionId) {
        try {
            submissionClient.updateSubmissionStatus(submissionId, SubmissionStatus.EVALUATED);
        } catch (Exception ex) {
            log.warn("Saved evaluation for submission {}, but failed to update submission status: {}",
                    submissionId, ex.getMessage());
        }
    }

    private EvaluationResponse mapToResponse(Evaluation evaluation) {
        return EvaluationResponse.builder()
                .evaluationId(evaluation.getEvaluationId())
                .submissionId(evaluation.getSubmissionId())
                .examId(evaluation.getExamId())
                .studentId(evaluation.getStudentId())
                .score(evaluation.getScore())
                .totalMarks(evaluation.getTotalMarks())
                .percentage(evaluation.getPercentage())
                .correctAnswers(evaluation.getCorrectAnswers())
                .totalQuestions(evaluation.getTotalQuestions())
                .resultStatus(evaluation.getResultStatus())
                .evaluatedAt(evaluation.getEvaluatedAt())
                .build();
    }

    private record GradingResult(
            double score,
            double totalMarks,
            double percentage,
            int correctAnswers,
            int totalQuestions,
            String resultStatus) {
    }
}
