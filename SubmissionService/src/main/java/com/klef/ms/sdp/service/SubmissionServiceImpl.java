package com.klef.ms.sdp.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.klef.ms.sdp.client.EvaluationClient;
import com.klef.ms.sdp.client.ExamClient;
import com.klef.ms.sdp.client.UserClient;
import com.klef.ms.sdp.dto.ExamResponse;
import com.klef.ms.sdp.dto.QuestionResponse;
import com.klef.ms.sdp.dto.SubmissionRequest;
import com.klef.ms.sdp.dto.SubmissionResponse;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.entity.ExamStatus;
import com.klef.ms.sdp.entity.Submission;
import com.klef.ms.sdp.entity.SubmissionStatus;
import com.klef.ms.sdp.exception.DuplicateSubmissionException;
import com.klef.ms.sdp.exception.InvalidSubmissionException;
import com.klef.ms.sdp.exception.SubmissionNotFoundException;
import com.klef.ms.sdp.repository.SubmissionRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository repository;
    private final UserClient userClient;
    private final ExamClient examclient;
    private final EvaluationClient evaluationClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public SubmissionResponse createSubmission(SubmissionRequest request) {
        validateAnswersPresent(request);

        if (repository.existsByExamIdAndStudentId(request.getExamId(), request.getStudentId())) {
            throw new DuplicateSubmissionException(request.getExamId(), request.getStudentId());
        }

        UserResponse user = userClient.getUserById(request.getStudentId());
        ExamResponse exam = examclient.getExamById(request.getExamId());

        if (exam.getStatus() != ExamStatus.ACTIVE) {
            throw new InvalidSubmissionException(
                    "Exam " + exam.getExamId() + " is not active for submissions (status: " + exam.getStatus() + ")");
        }

        Map<Long, String> normalizedQuestionAnswers = normalizeQuestionAnswers(request.getQuestionAnswers());
        List<String> normalizedAnswers = resolveOrderedAnswers(request.getAnswers(), normalizedQuestionAnswers, exam);

        Submission submission = Submission.builder()
                .examId(exam.getExamId())
                .studentId(user.getId())
                .answers(serializeJson(normalizedAnswers, "[]"))
                .questionAnswers(normalizedQuestionAnswers != null ? serializeJson(normalizedQuestionAnswers, null) : null)
                .submittedAt(LocalDateTime.now())
                .status(SubmissionStatus.SUBMITTED)
                .build();

        Submission savedSubmission = repository.save(submission);
        triggerAutoEvaluationSafely(savedSubmission);

        return mapToResponse(savedSubmission);
    }

    @Override
    public List<SubmissionResponse> getAllSubmissions() {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public SubmissionResponse getSubmissionById(Long submissionId) {
        Submission submission = repository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        return mapToResponse(submission);
    }

    @Override
    public SubmissionResponse updateSubmission(Long submissionId, SubmissionRequest request) {
        Submission submission = repository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));

        if (submission.getStatus() != SubmissionStatus.SUBMITTED) {
            throw new InvalidSubmissionException(
                    "Cannot update submission " + submissionId + " once it is " + submission.getStatus());
        }

        validateAnswersPresent(request);

        if (request.getExamId() != null) {
            submission.setExamId(request.getExamId());
        }
        if (request.getStudentId() != null) {
            submission.setStudentId(request.getStudentId());
        }

        Map<Long, String> normalizedQuestionAnswers = normalizeQuestionAnswers(request.getQuestionAnswers());
        List<String> normalizedAnswers = resolveOrderedAnswers(request.getAnswers(), normalizedQuestionAnswers, null);

        if (!normalizedAnswers.isEmpty()) {
            submission.setAnswers(serializeJson(normalizedAnswers, "[]"));
        }
        if (normalizedQuestionAnswers != null) {
            submission.setQuestionAnswers(serializeJson(normalizedQuestionAnswers, null));
        }

        Submission updatedSubmission = repository.save(submission);
        return mapToResponse(updatedSubmission);
    }

    @Override
    public SubmissionResponse updateSubmissionStatus(Long submissionId, SubmissionStatus status) {
        if (status == null) {
            throw new InvalidSubmissionException("Submission status must not be null");
        }
        Submission submission = repository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        submission.setStatus(status);
        Submission updated = repository.save(submission);
        return mapToResponse(updated);
    }

    @Override
    public void deleteSubmission(Long submissionId) {
        Submission submission = repository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));
        repository.delete(submission);
    }

    @Override
    public List<SubmissionResponse> getSubmissionsByStudent(Long studentId) {
        return repository.findByStudentId(studentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<SubmissionResponse> getSubmissionsByExam(Long examId) {
        return repository.findByExamId(examId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private void triggerAutoEvaluationSafely(Submission savedSubmission) {
        try {
            evaluationClient.evaluateSubmission(savedSubmission.getSubmissionId());
            savedSubmission.setStatus(SubmissionStatus.EVALUATED);
            repository.save(savedSubmission);
        } catch (Exception ex) {
            log.warn("Auto-evaluation could not be completed immediately for submission {}: {}",
                    savedSubmission.getSubmissionId(), ex.getMessage());
        }
    }

    private void validateAnswersPresent(SubmissionRequest request) {
        boolean hasAnswersList = request.getAnswers() != null && !request.getAnswers().isEmpty();
        boolean hasQuestionMap = request.getQuestionAnswers() != null && !request.getQuestionAnswers().isEmpty();
        if (!hasAnswersList && !hasQuestionMap) {
            throw new InvalidSubmissionException("Either answers list or questionAnswers map must not be empty");
        }
    }

    private Map<Long, String> normalizeQuestionAnswers(Map<Long, String> questionAnswers) {
        if (questionAnswers == null || questionAnswers.isEmpty()) {
            return null;
        }
        Map<Long, String> normalized = new LinkedHashMap<>();
        for (Map.Entry<Long, String> entry : questionAnswers.entrySet()) {
            if (entry.getKey() != null) {
                String value = entry.getValue() == null ? "" : entry.getValue().trim().toUpperCase();
                normalized.put(entry.getKey(), value);
            }
        }
        return normalized;
    }

    private List<String> resolveOrderedAnswers(
            List<String> rawAnswers,
            Map<Long, String> questionAnswers,
            ExamResponse exam) {
        if (rawAnswers != null && !rawAnswers.isEmpty()) {
            return rawAnswers.stream()
                    .map(ans -> ans == null ? "" : ans.trim().toUpperCase())
                    .collect(Collectors.toList());
        }
        if (questionAnswers == null || questionAnswers.isEmpty()) {
            return Collections.emptyList();
        }
        if (exam != null && exam.getQuestions() != null && !exam.getQuestions().isEmpty()) {
            return exam.getQuestions().stream()
                    .sorted(Comparator.comparing(QuestionResponse::getQuestionId))
                    .map(q -> questionAnswers.getOrDefault(q.getQuestionId(), ""))
                    .collect(Collectors.toList());
        }
        return new ArrayList<>(questionAnswers.values());
    }

    private SubmissionResponse mapToResponse(Submission submission) {
        return SubmissionResponse.builder()
                .submissionId(submission.getSubmissionId())
                .examId(submission.getExamId())
                .studentId(submission.getStudentId())
                .answers(deserializeAnswers(submission.getAnswers()))
                .questionAnswers(deserializeQuestionAnswers(submission.getQuestionAnswers()))
                .submittedAt(submission.getSubmittedAt())
                .status(submission.getStatus())
                .build();
    }

    private String serializeJson(Object value, String fallback) {
        if (value == null) {
            return fallback;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception e) {
            return fallback != null ? fallback : value.toString();
        }
    }

    private List<String> deserializeAnswers(String answersJson) {
        if (answersJson == null || answersJson.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(answersJson, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Arrays.asList(answersJson);
        }
    }

    private Map<Long, String> deserializeQuestionAnswers(String questionAnswersJson) {
        if (questionAnswersJson == null || questionAnswersJson.trim().isEmpty()) {
            return null;
        }
        try {
            return objectMapper.readValue(questionAnswersJson, new TypeReference<Map<Long, String>>() {});
        } catch (Exception e) {
            return null;
        }
    }
}
