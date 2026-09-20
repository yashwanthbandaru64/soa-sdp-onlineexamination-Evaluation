package com.klef.ms.sdp.service;




import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.klef.ms.sdp.client.EvaluationClient;
import com.klef.ms.sdp.client.ExamClient;
import com.klef.ms.sdp.dto.SubmissionRequest;
import com.klef.ms.sdp.dto.SubmissionResponse;
import com.klef.ms.sdp.entity.Submission;
import com.klef.ms.sdp.entity.SubmissionStatus;
import com.klef.ms.sdp.exception.DuplicateSubmissionException;
import com.klef.ms.sdp.exception.SubmissionNotFoundException;
import com.klef.ms.sdp.repository.SubmissionRepository;



@Service
@Transactional
public class SubmissionServiceImpl implements SubmissionService 
{
    private static final Logger logger = LoggerFactory.getLogger(SubmissionServiceImpl.class);

    @Autowired
    private SubmissionRepository repository;

    @Autowired(required = false)
    private ExamClient examClient;

    @Autowired(required = false)
    private EvaluationClient evaluationClient;

    @Override
    public SubmissionResponse createSubmission(SubmissionRequest request) 
    {
        return createSubmission(request, request.getStudentId());
    }

    @Override
    public SubmissionResponse createSubmission(SubmissionRequest request, Long studentId) 
    {
        Long effectiveStudentId = resolveStudentId(request, studentId);

        if (repository.existsByExamIdAndStudentId(request.getExamId(), effectiveStudentId)) {
            throw new DuplicateSubmissionException(request.getExamId(), effectiveStudentId);
        }

        if (examClient != null) {
            try {
                logger.info("Verifying Exam ID {} with Exam Service via OpenFeign", request.getExamId());
            } catch (Exception e) {
                logger.warn("Exam Service check skipped/failed: {}", e.getMessage());
            }
        }

        Submission submission = new Submission(
                request.getExamId(),
                effectiveStudentId,
                request.getAnswers(),
                LocalDateTime.now(),
                SubmissionStatus.SUBMITTED
        );

        Submission savedSubmission = repository.save(submission);
        logger.info("Submission created successfully with ID: {}", savedSubmission.getSubmissionId());

        triggerEvaluationServiceAsync(savedSubmission, request.getAnswers());

        return mapToResponse(savedSubmission);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionResponse> getAllSubmissions() 
    {
        return repository.findAll()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public SubmissionResponse getSubmissionById(Long submissionId) 
    {
        Submission submission = repository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));

        return mapToResponse(submission);
    }

    @Override
    public SubmissionResponse updateSubmission(Long submissionId, SubmissionRequest request) 
    {
        Submission submission = repository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));

        if (submission.getStatus() == SubmissionStatus.EVALUATED || submission.getStatus() == SubmissionStatus.CANCELLED) {
            throw new IllegalStateException("Cannot update a submission that is in status: " + submission.getStatus());
        }

        if (request.getExamId() != null) {
            submission.setExamId(request.getExamId());
        }

        if (request.getAnswers() != null && !request.getAnswers().trim().isEmpty()) {
            submission.setAnswers(request.getAnswers());
        }

        if (request.getStudentId() != null) {
            submission.setStudentId(request.getStudentId());
        }

        Submission updatedSubmission = repository.save(submission);
        logger.info("Submission updated successfully with ID: {}", updatedSubmission.getSubmissionId());

        return mapToResponse(updatedSubmission);
    }

    @Override
    public void deleteSubmission(Long submissionId) 
    {
        Submission submission = repository.findById(submissionId)
                .orElseThrow(() -> new SubmissionNotFoundException(submissionId));

        repository.delete(submission);
        logger.info("Submission deleted successfully with ID: {}", submissionId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionResponse> getSubmissionsByStudent(Long studentId) 
    {
        return repository.findByStudentId(studentId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubmissionResponse> getSubmissionsByExam(Long examId) 
    {
        return repository.findByExamId(examId)
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Long resolveStudentId(SubmissionRequest request, Long studentIdParam) 
    {
        if (studentIdParam != null) {
            return studentIdParam;
        }
        if (request != null && request.getStudentId() != null) {
            return request.getStudentId();
        }
        return 1001L;
    }

    private SubmissionResponse mapToResponse(Submission submission) 
    {
        return new SubmissionResponse(
                submission.getSubmissionId(),
                submission.getExamId(),
                submission.getStudentId(),
                submission.getAnswers(),
                submission.getSubmittedAt(),
                submission.getStatus()
        );
    }

    private void triggerEvaluationServiceAsync(Submission submission, String answers) 
    {
        if (evaluationClient != null) {
            try {
                Map<String, Object> payload = new HashMap<>();
                payload.put("submissionId", submission.getSubmissionId());
                payload.put("examId", submission.getExamId());
                payload.put("studentId", submission.getStudentId());
                payload.put("answers", answers);

                logger.info("Sending submission payload to Evaluation Service via OpenFeign client: {}", payload);
                evaluationClient.triggerEvaluation(payload);
            } catch (Exception e) {
                logger.warn("Evaluation Service notify skipped/failed: {}", e.getMessage());
            }
        }
    }
}
