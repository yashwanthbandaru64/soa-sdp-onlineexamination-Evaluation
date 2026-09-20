package com.klef.soa.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.klef.soa.dto.ExamRequest;
import com.klef.soa.dto.ExamResponse;
import com.klef.soa.dto.QuestionRequest;
import com.klef.soa.dto.QuestionResponse;
import com.klef.soa.entity.Exam;
import com.klef.soa.entity.ExamStatus;
import com.klef.soa.entity.Question;
import com.klef.soa.exception.ExamNotFoundException;
import com.klef.soa.exception.QuestionNotFoundException;
import com.klef.soa.repository.ExamRepository;
import com.klef.soa.repository.QuestionRepository;

/**
 * Service implementation for managing Exam and Question lifecycle.
 */
@Service
@Transactional
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;

    @Autowired
    public ExamServiceImpl(ExamRepository examRepository, QuestionRepository questionRepository) {
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
    }

    @Override
    public ExamResponse createExam(ExamRequest request) {
        Exam exam = new Exam();
        exam.setTitle(request.getTitle());
        exam.setDescription(request.getDescription());
        exam.setDuration(request.getDuration());
        exam.setTotalMarks(request.getTotalMarks());
        exam.setStatus(request.getStatus() != null ? request.getStatus() : ExamStatus.DRAFT);

        Exam savedExam = examRepository.save(exam);
        return mapToExamResponse(savedExam);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamResponse> getAllExams() {
        return examRepository.findAll().stream()
                .map(this::mapToExamResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ExamResponse getExamById(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ExamNotFoundException("Exam not found with id: " + examId));
        return mapToExamResponse(exam);
    }

    @Override
    @Transactional(readOnly = true)
    public Boolean validateExam(Long examId) {
        return examRepository.findById(examId)
                .map(exam -> exam.getStatus() == ExamStatus.ACTIVE || exam.getStatus() == ExamStatus.DRAFT)
                .orElse(false);
    }

    @Override
    public ExamResponse updateExam(Long examId, ExamRequest request) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ExamNotFoundException("Exam not found with id: " + examId));

        exam.setTitle(request.getTitle());
        exam.setDescription(request.getDescription());
        exam.setDuration(request.getDuration());
        exam.setTotalMarks(request.getTotalMarks());
        if (request.getStatus() != null) {
            exam.setStatus(request.getStatus());
        }

        Exam updatedExam = examRepository.save(exam);
        return mapToExamResponse(updatedExam);
    }

    @Override
    public void deleteExam(Long examId) {
        if (!examRepository.existsById(examId)) {
            throw new ExamNotFoundException("Exam not found with id: " + examId);
        }
        examRepository.deleteById(examId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamResponse> getExamsByStatus(ExamStatus status) {
        return examRepository.findByStatus(status).stream()
                .map(this::mapToExamResponse)
                .collect(Collectors.toList());
    }

    @Override
    public QuestionResponse addQuestionToExam(Long examId, QuestionRequest request) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ExamNotFoundException("Exam not found with id: " + examId));

        Question question = new Question();
        question.setQuestionText(request.getQuestionText());
        question.setOptionA(request.getOptionA());
        question.setOptionB(request.getOptionB());
        question.setOptionC(request.getOptionC());
        question.setOptionD(request.getOptionD());
        question.setCorrectOption(request.getCorrectOption().toUpperCase().trim());
        question.setMarks(request.getMarks());

        exam.addQuestion(question);
        Question savedQuestion = questionRepository.save(question);
        return mapToQuestionResponse(savedQuestion);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestionsByExamId(Long examId) {
        if (!examRepository.existsById(examId)) {
            throw new ExamNotFoundException("Exam not found with id: " + examId);
        }
        return questionRepository.findByExamExamId(examId).stream()
                .map(this::mapToQuestionResponse)
                .collect(Collectors.toList());
    }

    @Override
    public QuestionResponse updateQuestion(Long questionId, QuestionRequest request) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new QuestionNotFoundException("Question not found with id: " + questionId));

        question.setQuestionText(request.getQuestionText());
        question.setOptionA(request.getOptionA());
        question.setOptionB(request.getOptionB());
        question.setOptionC(request.getOptionC());
        question.setOptionD(request.getOptionD());
        question.setCorrectOption(request.getCorrectOption().toUpperCase().trim());
        question.setMarks(request.getMarks());

        Question updatedQuestion = questionRepository.save(question);
        return mapToQuestionResponse(updatedQuestion);
    }

    @Override
    public void deleteQuestion(Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new QuestionNotFoundException("Question not found with id: " + questionId));
        questionRepository.delete(question);
    }

    private ExamResponse mapToExamResponse(Exam exam) {
        List<QuestionResponse> questionResponses = exam.getQuestions().stream()
                .map(this::mapToQuestionResponse)
                .collect(Collectors.toList());

        return new ExamResponse(
                exam.getExamId(),
                exam.getTitle(),
                exam.getDescription(),
                exam.getDuration(),
                exam.getTotalMarks(),
                exam.getStatus(),
                exam.getCreatedAt(),
                exam.getUpdatedAt(),
                questionResponses
        );
    }

    private QuestionResponse mapToQuestionResponse(Question question) {
        return new QuestionResponse(
                question.getQuestionId(),
                question.getExam() != null ? question.getExam().getExamId() : null,
                question.getQuestionText(),
                question.getOptionA(),
                question.getOptionB(),
                question.getOptionC(),
                question.getOptionD(),
                question.getCorrectOption(),
                question.getMarks()
        );
    }
}
