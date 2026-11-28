package com.klef.ms.sdp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klef.ms.sdp.client.EvaluationClient;
import com.klef.ms.sdp.client.ExamClient;
import com.klef.ms.sdp.client.UserClient;
import com.klef.ms.sdp.dto.EvaluationResponse;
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
import com.klef.ms.sdp.repository.SubmissionRepository;

@ExtendWith(MockitoExtension.class)
class SubmissionServiceImplTest {

    @Mock
    private SubmissionRepository repository;

    @Mock
    private UserClient userClient;

    @Mock
    private ExamClient examClient;

    @Mock
    private EvaluationClient evaluationClient;

    @InjectMocks
    private SubmissionServiceImpl submissionService;

    @Test
    void createSubmission_withQuestionAnswersMap_triggersAutoEvaluation() {
        SubmissionRequest request = SubmissionRequest.builder()
                .examId(1L)
                .studentId(10L)
                .questionAnswers(Map.of(102L, "c", 101L, "a"))
                .build();

        ExamResponse exam = ExamResponse.builder()
                .examId(1L)
                .status(ExamStatus.ACTIVE)
                .questions(List.of(
                        QuestionResponse.builder().questionId(101L).build(),
                        QuestionResponse.builder().questionId(102L).build()
                ))
                .build();

        when(repository.existsByExamIdAndStudentId(1L, 10L)).thenReturn(false);
        when(userClient.getUserById(10L)).thenReturn(UserResponse.builder().id(10L).build());
        when(examClient.getExamById(1L)).thenReturn(exam);
        when(repository.save(any(Submission.class))).thenAnswer(inv -> {
            Submission sub = inv.getArgument(0);
            if (sub.getSubmissionId() == null) {
                sub.setSubmissionId(55L);
            }
            return sub;
        });
        when(evaluationClient.evaluateSubmission(55L))
                .thenReturn(EvaluationResponse.builder().evaluationId(9L).submissionId(55L).score(20.0).resultStatus("PASS").build());

        SubmissionResponse response = submissionService.createSubmission(request);

        assertEquals(55L, response.getSubmissionId());
        assertEquals(SubmissionStatus.EVALUATED, response.getStatus());
        assertEquals(List.of("A", "C"), response.getAnswers());
        assertEquals(Map.of(101L, "A", 102L, "C"), response.getQuestionAnswers());
    }

    @Test
    void createSubmission_keepsSubmittedStatusWhenEvaluationServiceUnavailable() {
        SubmissionRequest request = SubmissionRequest.builder()
                .examId(1L)
                .studentId(10L)
                .answers(List.of("a", "b"))
                .build();

        when(repository.existsByExamIdAndStudentId(1L, 10L)).thenReturn(false);
        when(userClient.getUserById(10L)).thenReturn(UserResponse.builder().id(10L).build());
        when(examClient.getExamById(1L)).thenReturn(ExamResponse.builder().examId(1L).status(ExamStatus.ACTIVE).build());
        when(repository.save(any(Submission.class))).thenAnswer(inv -> {
            Submission sub = inv.getArgument(0);
            sub.setSubmissionId(77L);
            return sub;
        });
        when(evaluationClient.evaluateSubmission(77L)).thenThrow(new RuntimeException("Evaluation service down"));

        SubmissionResponse response = submissionService.createSubmission(request);

        assertEquals(SubmissionStatus.SUBMITTED, response.getStatus());
        assertEquals(List.of("A", "B"), response.getAnswers());
    }

    @Test
    void createSubmission_rejectsInactiveOrDraftExam() {
        SubmissionRequest request = SubmissionRequest.builder()
                .examId(1L)
                .studentId(10L)
                .answers(List.of("A"))
                .build();

        when(repository.existsByExamIdAndStudentId(1L, 10L)).thenReturn(false);
        when(userClient.getUserById(10L)).thenReturn(UserResponse.builder().id(10L).build());
        when(examClient.getExamById(1L)).thenReturn(ExamResponse.builder().examId(1L).status(ExamStatus.DRAFT).build());

        assertThrows(InvalidSubmissionException.class, () -> submissionService.createSubmission(request));
    }

    @Test
    void createSubmission_rejectsDuplicateSubmission() {
        SubmissionRequest request = SubmissionRequest.builder()
                .examId(1L)
                .studentId(10L)
                .answers(List.of("A"))
                .build();

        when(repository.existsByExamIdAndStudentId(1L, 10L)).thenReturn(true);

        assertThrows(DuplicateSubmissionException.class, () -> submissionService.createSubmission(request));
    }

    @Test
    void updateSubmission_rejectsEvaluatedSubmission() {
        Submission existing = Submission.builder()
                .submissionId(5L)
                .examId(1L)
                .studentId(10L)
                .status(SubmissionStatus.EVALUATED)
                .answers("[\"A\"]")
                .build();
        when(repository.findById(5L)).thenReturn(Optional.of(existing));

        SubmissionRequest request = SubmissionRequest.builder()
                .examId(1L)
                .studentId(10L)
                .answers(List.of("B"))
                .build();

        assertThrows(InvalidSubmissionException.class, () -> submissionService.updateSubmission(5L, request));
    }
}
