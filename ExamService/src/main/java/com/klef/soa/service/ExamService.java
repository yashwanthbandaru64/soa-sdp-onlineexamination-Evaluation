package com.klef.soa.service;

import java.util.List;

import com.klef.soa.dto.ExamRequest;
import com.klef.soa.dto.ExamResponse;
import com.klef.soa.dto.QuestionRequest;
import com.klef.soa.dto.QuestionResponse;
import com.klef.soa.entity.ExamStatus;

/**
 * Service interface defining business logic for managing Exams and Questions.
 */
public interface ExamService {

    ExamResponse createExam(ExamRequest request);

    List<ExamResponse> getAllExams();

    ExamResponse getExamById(Long examId);

    ExamResponse getExamWithAnswersById(Long examId);

    Boolean validateExam(Long examId);

    ExamResponse updateExam(Long examId, ExamRequest request);

    void deleteExam(Long examId);

    List<ExamResponse> getExamsByStatus(ExamStatus status);

    QuestionResponse addQuestionToExam(Long examId, QuestionRequest request);

    List<QuestionResponse> getQuestionsByExamId(Long examId);

    QuestionResponse updateQuestion(Long questionId, QuestionRequest request);

    void deleteQuestion(Long questionId);
}
