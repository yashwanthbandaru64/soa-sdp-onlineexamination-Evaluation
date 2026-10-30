package com.klef.ms.sdp.service;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.klef.ms.sdp.client.ExamClient;
import com.klef.ms.sdp.client.UserClient;
import com.klef.ms.sdp.dto.ExamResponse;
import com.klef.ms.sdp.dto.SubmissionRequest;
import com.klef.ms.sdp.dto.SubmissionResponse;
import com.klef.ms.sdp.dto.UserResponse;
import com.klef.ms.sdp.entity.Submission;
import com.klef.ms.sdp.entity.SubmissionStatus;
import com.klef.ms.sdp.exception.DuplicateSubmissionException;
import com.klef.ms.sdp.exception.SubmissionNotFoundException;
import com.klef.ms.sdp.repository.SubmissionRepository;

import lombok.RequiredArgsConstructor;

@Service

@RequiredArgsConstructor
public class SubmissionServiceImpl implements SubmissionService {

    private final SubmissionRepository repository;
    private final UserClient userClient;
    private final ExamClient examclient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public SubmissionResponse createSubmission(SubmissionRequest request) {
        if (repository.existsByExamIdAndStudentId(request.getExamId(), request.getStudentId())) {
            throw new DuplicateSubmissionException(request.getExamId(), request.getStudentId());
        }
        UserResponse user= userClient.getUserById(request.getStudentId());
         ExamResponse exam= examclient.getExamById(request.getExamId());

        Submission submission = Submission.builder()
                .examId(exam.getExamId())
                .studentId(user.getId())
                .answers(serializeAnswers(request.getAnswers()))
                .submittedAt(LocalDateTime.now())
                .status(SubmissionStatus.SUBMITTED)
                .build();

        Submission savedSubmission = repository.save(submission);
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

        if (request.getExamId() != null) {
            submission.setExamId(request.getExamId());
        }
        if (request.getStudentId() != null) {
            submission.setStudentId(request.getStudentId());
        }
        if (request.getAnswers() != null && !request.getAnswers().isEmpty()) {
            submission.setAnswers(serializeAnswers(request.getAnswers()));
        }

        Submission updatedSubmission = repository.save(submission);
        return mapToResponse(updatedSubmission);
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

    private SubmissionResponse mapToResponse(Submission submission) {
        return SubmissionResponse.builder()
                .submissionId(submission.getSubmissionId())
                .examId(submission.getExamId())
                .studentId(submission.getStudentId())
                .answers(deserializeAnswers(submission.getAnswers()))
                .submittedAt(submission.getSubmittedAt())
                .status(submission.getStatus())
                .build();
    }

    private String serializeAnswers(List<String> answersList) {
        if (answersList == null) return "[]";
        try {
            return objectMapper.writeValueAsString(answersList);
        } catch (Exception e) {
            return answersList.toString();
        }
    }

    private List<String> deserializeAnswers(String answersJson) {
        if (answersJson == null || answersJson.trim().isEmpty()) return Collections.emptyList();
        try {
            return objectMapper.readValue(answersJson, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Arrays.asList(answersJson);
        }
    }

}
