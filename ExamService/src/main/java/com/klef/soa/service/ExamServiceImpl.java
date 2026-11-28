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
import com.klef.soa.exception.InvalidExamStateException;
import com.klef.soa.exception.QuestionNotFoundException;
import com.klef.soa.repository.ExamRepository;
import com.klef.soa.repository.QuestionRepository;

/**
 * Service implementation for managing Exam and Question lifecycle.
 */
@Service
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;

    @Autowired
    public ExamServiceImpl(ExamRepository examRepository, QuestionRepository questionRepository) {
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
    }

    @Override
    @Transactional
    public ExamResponse createExam(ExamRequest request) {
        ExamStatus status = request.getStatus() != null ? request.getStatus() : ExamStatus.DRAFT;
        if (status == ExamStatus.ACTIVE) {
            throw new InvalidExamStateException("Cannot activate an exam without any questions");
        }

        Exam exam = new Exam();
        exam.setTitle(request.getTitle());
        exam.setDescription(request.getDescription());
        exam.setDuration(request.getDuration());
        exam.setTotalMarks(0.0);
        exam.setStatus(status);

        Exam savedExam = examRepository.save(exam);
        return mapToExamResponse(savedExam, true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExamResponse> getAllExams() {
        return examRepository.findAll().stream()
                .map(exam -> mapToExamResponse(exam, false))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ExamResponse getExamById(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ExamNotFoundException("Exam not found with id: " + examId));
        return mapToExamResponse(exam, false);
    }

    @Override
    @Transactional(readOnly = true)
    public ExamResponse getExamWithAnswersById(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ExamNotFoundException("Exam not found with id: " + examId));
        return mapToExamResponse(exam, true);
    }

    @Override
    @Transactional(readOnly = true)
    public Boolean validateExam(Long examId) {
        return examRepository.findById(examId)
                .map(exam -> exam.getStatus() == ExamStatus.ACTIVE
                        && exam.getTotalMarks() != null
                        && exam.getTotalMarks() > 0
                        && !exam.getQuestions().isEmpty())
                .orElse(false);
    }

    @Override
    @Transactional
    public ExamResponse updateExam(Long examId, ExamRequest request) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ExamNotFoundException("Exam not found with id: " + examId));

        recalculateTotalMarks(exam);

        if (request.getStatus() == ExamStatus.ACTIVE
                && (exam.getQuestions().isEmpty() || exam.getTotalMarks() <= 0)) {
            throw new InvalidExamStateException("Cannot activate an exam without any questions");
        }

        exam.setTitle(request.getTitle());
        exam.setDescription(request.getDescription());
        exam.setDuration(request.getDuration());
        if (request.getStatus() != null) {
            exam.setStatus(request.getStatus());
        }

        Exam updatedExam = examRepository.save(exam);
        return mapToExamResponse(updatedExam, true);
    }

    @Override
    @Transactional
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
                .map(exam -> mapToExamResponse(exam, false))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public QuestionResponse addQuestionToExam(Long examId, QuestionRequest request) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ExamNotFoundException("Exam not found with id: " + examId));

        Question question = new Question();
        applyQuestionFields(question, request);

        exam.addQuestion(question);
        Question savedQuestion = questionRepository.save(question);
        recalculateTotalMarks(exam);
        examRepository.save(exam);

        return mapToQuestionResponse(savedQuestion, true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuestionResponse> getQuestionsByExamId(Long examId) {
        if (!examRepository.existsById(examId)) {
            throw new ExamNotFoundException("Exam not found with id: " + examId);
        }
        return questionRepository.findByExamExamIdOrderByQuestionIdAsc(examId).stream()
                .map(question -> mapToQuestionResponse(question, false))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public QuestionResponse updateQuestion(Long questionId, QuestionRequest request) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new QuestionNotFoundException("Question not found with id: " + questionId));

        applyQuestionFields(question, request);
        Question updatedQuestion = questionRepository.save(question);

        Exam exam = updatedQuestion.getExam();
        if (exam != null) {
            recalculateTotalMarks(exam);
            examRepository.save(exam);
        }

        return mapToQuestionResponse(updatedQuestion, true);
    }

    @Override
    @Transactional
    public void deleteQuestion(Long questionId) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new QuestionNotFoundException("Question not found with id: " + questionId));

        Exam exam = question.getExam();
        if (exam != null) {
            exam.removeQuestion(question);
            recalculateTotalMarks(exam);
            examRepository.save(exam);
        } else {
            questionRepository.delete(question);
        }
    }

    private void applyQuestionFields(Question question, QuestionRequest request) {
        question.setQuestionText(request.getQuestionText());
        question.setOptionA(request.getOptionA());
        question.setOptionB(request.getOptionB());
        question.setOptionC(request.getOptionC());
        question.setOptionD(request.getOptionD());
        question.setCorrectOption(request.getCorrectOption().toUpperCase().trim());
        question.setMarks(request.getMarks());
    }

    private void recalculateTotalMarks(Exam exam) {
        double sum = exam.getQuestions().stream()
                .mapToDouble(q -> q.getMarks() != null ? q.getMarks() : 0.0)
                .sum();
        exam.setTotalMarks(sum);
    }

    private ExamResponse mapToExamResponse(Exam exam, boolean includeCorrectOption) {
        List<QuestionResponse> questionResponses = exam.getQuestions().stream()
                .map(question -> mapToQuestionResponse(question, includeCorrectOption))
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

    private QuestionResponse mapToQuestionResponse(Question question, boolean includeCorrectOption) {
        return new QuestionResponse(
                question.getQuestionId(),
                question.getExam() != null ? question.getExam().getExamId() : null,
                question.getQuestionText(),
                question.getOptionA(),
                question.getOptionB(),
                question.getOptionC(),
                question.getOptionD(),
                includeCorrectOption ? question.getCorrectOption() : null,
                question.getMarks()
        );
    }
}
