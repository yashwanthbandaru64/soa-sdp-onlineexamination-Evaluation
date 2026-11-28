package com.klef.soa.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.klef.soa.dto.ExamRequest;
import com.klef.soa.dto.ExamResponse;
import com.klef.soa.dto.QuestionRequest;
import com.klef.soa.dto.QuestionResponse;
import com.klef.soa.entity.Exam;
import com.klef.soa.entity.ExamStatus;
import com.klef.soa.entity.Question;
import com.klef.soa.exception.InvalidExamStateException;
import com.klef.soa.repository.ExamRepository;
import com.klef.soa.repository.QuestionRepository;

@ExtendWith(MockitoExtension.class)
class ExamServiceImplTest {

    @Mock
    private ExamRepository examRepository;

    @Mock
    private QuestionRepository questionRepository;

    @InjectMocks
    private ExamServiceImpl examService;

    @Test
    void createExam_initializesTotalMarksToZeroAndRejectsImmediateActivation() {
        ExamRequest validRequest = new ExamRequest("Java Basics", "Core Java", 30, 999.0, ExamStatus.DRAFT);
        when(examRepository.save(any(Exam.class))).thenAnswer(inv -> {
            Exam saved = inv.getArgument(0);
            saved.setExamId(1L);
            return saved;
        });

        ExamResponse response = examService.createExam(validRequest);
        assertEquals(0.0, response.getTotalMarks());
        assertEquals(ExamStatus.DRAFT, response.getStatus());

        ExamRequest activeWithoutQuestions = new ExamRequest("Java Basics", "Core Java", 30, null, ExamStatus.ACTIVE);
        assertThrows(InvalidExamStateException.class, () -> examService.createExam(activeWithoutQuestions));
    }

    @Test
    void questionCrud_recalculatesExamTotalMarksAutomatically() {
        Exam exam = new Exam(1L, "Java Basics", "Core Java", 30, 0.0, ExamStatus.DRAFT);
        when(examRepository.findById(1L)).thenReturn(Optional.of(exam));
        when(questionRepository.save(any(Question.class))).thenAnswer(inv -> {
            Question q = inv.getArgument(0);
            if (q.getQuestionId() == null) {
                q.setQuestionId(exam.getQuestions().size() == 1 ? 101L : 102L);
            }
            return q;
        });
        when(examRepository.save(any(Exam.class))).thenAnswer(inv -> inv.getArgument(0));

        examService.addQuestionToExam(1L, new QuestionRequest("Q1", "A", "B", "C", "D", "a", 5.0));
        assertEquals(5.0, exam.getTotalMarks());

        examService.addQuestionToExam(1L, new QuestionRequest("Q2", "A", "B", "C", "D", "b", 10.0));
        assertEquals(15.0, exam.getTotalMarks());

        Question q2 = exam.getQuestions().get(1);
        when(questionRepository.findById(102L)).thenReturn(Optional.of(q2));
        examService.updateQuestion(102L, new QuestionRequest("Q2 updated", "A", "B", "C", "D", "c", 15.0));
        assertEquals(20.0, exam.getTotalMarks());

        examService.deleteQuestion(102L);
        assertEquals(5.0, exam.getTotalMarks());
        assertEquals(1, exam.getQuestions().size());
    }

    @Test
    void updateExam_rejectsActivationWithZeroQuestionsAndPreservesCalculatedMarks() {
        Exam emptyExam = new Exam(1L, "Empty", "No questions", 30, 0.0, ExamStatus.DRAFT);
        when(examRepository.findById(1L)).thenReturn(Optional.of(emptyExam));

        ExamRequest activateRequest = new ExamRequest("Empty", "No questions", 30, 100.0, ExamStatus.ACTIVE);
        assertThrows(InvalidExamStateException.class, () -> examService.updateExam(1L, activateRequest));

        Exam populatedExam = createSampleExam(ExamStatus.DRAFT);
        when(examRepository.findById(2L)).thenReturn(Optional.of(populatedExam));
        when(examRepository.save(any(Exam.class))).thenAnswer(inv -> inv.getArgument(0));

        ExamResponse activated = examService.updateExam(2L, activateRequest);
        assertEquals(ExamStatus.ACTIVE, activated.getStatus());
        assertEquals(10.0, activated.getTotalMarks());
    }

    @Test
    void getExamById_hidesCorrectOptionFromStudents() {
        Exam exam = createSampleExam(ExamStatus.ACTIVE);
        when(examRepository.findById(1L)).thenReturn(Optional.of(exam));

        ExamResponse response = examService.getExamById(1L);

        assertEquals(1, response.getQuestions().size());
        assertNull(response.getQuestions().get(0).getCorrectOption());
    }

    @Test
    void getExamWithAnswersById_includesCorrectOptionForEvaluation() {
        Exam exam = createSampleExam(ExamStatus.ACTIVE);
        when(examRepository.findById(1L)).thenReturn(Optional.of(exam));

        ExamResponse response = examService.getExamWithAnswersById(1L);

        assertEquals("B", response.getQuestions().get(0).getCorrectOption());
    }

    @Test
    void getQuestionsByExamId_hidesCorrectOption() {
        Exam exam = createSampleExam(ExamStatus.ACTIVE);
        when(examRepository.existsById(1L)).thenReturn(true);
        when(questionRepository.findByExamExamIdOrderByQuestionIdAsc(1L)).thenReturn(exam.getQuestions());

        List<QuestionResponse> responses = examService.getQuestionsByExamId(1L);

        assertEquals(1, responses.size());
        assertNull(responses.get(0).getCorrectOption());
    }

    @Test
    void validateExam_returnsTrueOnlyForActiveExamsWithQuestionsAndMarks() {
        Exam emptyActive = new Exam(5L, "Empty Active", "No questions", 30, 0.0, ExamStatus.ACTIVE);
        when(examRepository.findById(1L)).thenReturn(Optional.of(createSampleExam(ExamStatus.ACTIVE)));
        when(examRepository.findById(2L)).thenReturn(Optional.of(createSampleExam(ExamStatus.DRAFT)));
        when(examRepository.findById(3L)).thenReturn(Optional.of(createSampleExam(ExamStatus.INACTIVE)));
        when(examRepository.findById(4L)).thenReturn(Optional.empty());
        when(examRepository.findById(5L)).thenReturn(Optional.of(emptyActive));

        assertTrue(examService.validateExam(1L));
        assertFalse(examService.validateExam(2L));
        assertFalse(examService.validateExam(3L));
        assertFalse(examService.validateExam(4L));
        assertFalse(examService.validateExam(5L));
    }

    private Exam createSampleExam(ExamStatus status) {
        Exam exam = new Exam(1L, "Java Basics", "Core Java", 30, 10.0, status);
        Question q = new Question("What is JVM?", "Compiler", "Virtual Machine", "Database", "Browser", "B", 10.0);
        q.setQuestionId(101L);
        exam.addQuestion(q);
        return exam;
    }
}
