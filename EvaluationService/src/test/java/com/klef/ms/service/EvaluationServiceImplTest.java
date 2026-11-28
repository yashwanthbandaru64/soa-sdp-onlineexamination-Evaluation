package com.klef.ms.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klef.ms.client.ExamClient;
import com.klef.ms.client.SubmissionClient;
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

@ExtendWith(MockitoExtension.class)
class EvaluationServiceImplTest {

    @Mock
    private EvaluationRepository repository;

    @Mock
    private SubmissionClient submissionClient;

    @Mock
    private ExamClient examClient;

    @InjectMocks
    private EvaluationServiceImpl evaluationService;

    @Test
    void evaluateSubmission_usingQuestionIdMap_computesScoreAndPassStatus() {
        SubmissionResponse submission = SubmissionResponse.builder()
                .submissionId(100L)
                .examId(1L)
                .studentId(7L)
                .questionAnswers(Map.of(11L, "a", 12L, "D", 13L, "c"))
                .status(SubmissionStatus.SUBMITTED)
                .build();

        ExamResponse exam = sampleExam();

        when(repository.existsBySubmissionId(100L)).thenReturn(false);
        when(submissionClient.getSubmissionById(100L)).thenReturn(submission);
        when(examClient.getExamWithAnswersById(1L)).thenReturn(exam);
        when(repository.save(any(Evaluation.class))).thenAnswer(inv -> {
            Evaluation ev = inv.getArgument(0);
            ev.setEvaluationId(500L);
            return ev;
        });

        EvaluationResponse result = evaluationService.evaluateSubmission(100L);

        assertEquals(500L, result.getEvaluationId());
        assertEquals(10.0, result.getScore());
        assertEquals(15.0, result.getTotalMarks());
        assertEquals(66.67, result.getPercentage());
        assertEquals(2, result.getCorrectAnswers());
        assertEquals(3, result.getTotalQuestions());
        assertEquals("PASS", result.getResultStatus());
        verify(submissionClient).updateSubmissionStatus(100L, SubmissionStatus.EVALUATED);
    }

    @Test
    void evaluateSubmission_usingPositionalAnswers_computesFailStatus() {
        SubmissionResponse submission = SubmissionResponse.builder()
                .submissionId(101L)
                .examId(1L)
                .studentId(8L)
                .answers(List.of("B", "b ", "D"))
                .status(SubmissionStatus.SUBMITTED)
                .build();

        when(repository.existsBySubmissionId(101L)).thenReturn(false);
        when(submissionClient.getSubmissionById(101L)).thenReturn(submission);
        when(examClient.getExamWithAnswersById(1L)).thenReturn(sampleExam());
        when(repository.save(any(Evaluation.class))).thenAnswer(inv -> inv.getArgument(0));

        EvaluationResponse result = evaluationService.evaluateSubmission(101L);

        assertEquals(5.0, result.getScore());
        assertEquals(33.33, result.getPercentage());
        assertEquals(1, result.getCorrectAnswers());
        assertEquals("FAIL", result.getResultStatus());
    }

    @Test
    void evaluateSubmission_rejectsDuplicateEvaluation() {
        when(repository.existsBySubmissionId(100L)).thenReturn(true);

        assertThrows(DuplicateEvaluationException.class, () -> evaluationService.evaluateSubmission(100L));
    }

    @Test
    void evaluateSubmission_rejectsCancelledSubmission() {
        SubmissionResponse cancelled = SubmissionResponse.builder()
                .submissionId(102L)
                .examId(1L)
                .studentId(8L)
                .status(SubmissionStatus.CANCELLED)
                .build();
        when(repository.existsBySubmissionId(102L)).thenReturn(false);
        when(submissionClient.getSubmissionById(102L)).thenReturn(cancelled);

        assertThrows(InvalidEvaluationException.class, () -> evaluationService.evaluateSubmission(102L));
    }

    @Test
    void getEvaluationById_throwsNotFoundExceptionWhenMissing() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(EvaluationNotFoundException.class, () -> evaluationService.getEvaluationById(999L));
    }

    private ExamResponse sampleExam() {
        return ExamResponse.builder()
                .examId(1L)
                .totalMarks(15.0)
                .questions(List.of(
                        QuestionResponse.builder().questionId(11L).correctOption("A").marks(5.0).build(),
                        QuestionResponse.builder().questionId(12L).correctOption("B").marks(5.0).build(),
                        QuestionResponse.builder().questionId(13L).correctOption("C").marks(5.0).build()
                ))
                .build();
    }
}
