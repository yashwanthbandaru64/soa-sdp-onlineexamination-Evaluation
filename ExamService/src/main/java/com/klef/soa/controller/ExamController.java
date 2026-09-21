package com.klef.soa.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.soa.dto.ExamRequest;
import com.klef.soa.dto.ExamResponse;
import com.klef.soa.dto.QuestionRequest;
import com.klef.soa.dto.QuestionResponse;
import com.klef.soa.entity.ExamStatus;
import com.klef.soa.service.ExamService;

import jakarta.validation.Valid;

/**
 * REST Controller exposing management APIs for Exams and Question Banks.
 */
@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/exams")
public class ExamController {

    private final ExamService examService;

    @Autowired
    public ExamController(ExamService examService) {
        this.examService = examService;
    }

    /**
     * 1. CREATE Exam
     * POST /api/exams/addexam
     */
    @PostMapping("/addexam")
    public ResponseEntity<ExamResponse> createExam(@Valid @RequestBody ExamRequest request) {
        ExamResponse response = examService.createExam(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * 2. READ ALL Exams
     * GET /api/exams/allexams
     */
    @GetMapping("/allexams")
    public ResponseEntity<List<ExamResponse>> getAllExams() {
        List<ExamResponse> responses = examService.getAllExams();
        return ResponseEntity.ok(responses);
    }

    /**
     * 3. READ Exam BY ID
     * GET /api/exams/{examId}  and GET /api/exams/exambyid/{examId}
     */
    @GetMapping("/{examId}")
    public ResponseEntity<ExamResponse> getExamById(@PathVariable("examId") Long examId) {
        ExamResponse response = examService.getExamById(examId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/exambyid/{examId}")
    public ResponseEntity<ExamResponse> getExamByIdAlias(@PathVariable("examId") Long examId) {
        return getExamById(examId);
    }

    /**
     * 4. VALIDATE Exam (Inter-service OpenFeign endpoint for Submission Service)
     * GET /api/exams/{examId}/validate
     */
    @GetMapping("/{examId}/validate")
    public ResponseEntity<Boolean> validateExam(@PathVariable("examId") Long examId) {
        Boolean isValid = examService.validateExam(examId);
        return ResponseEntity.ok(isValid);
    }

    /**
     * 5. UPDATE Exam
     * PUT /api/exams/update/{examId}
     */
    @PutMapping("/update/{examId}")
    public ResponseEntity<ExamResponse> updateExam(
            @PathVariable("examId") Long examId,
            @Valid @RequestBody ExamRequest request) {
        ExamResponse response = examService.updateExam(examId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 6. DELETE Exam
     * DELETE /api/exams/delete/{examId}
     */
    @DeleteMapping("/delete/{examId}")
    public ResponseEntity<Void> deleteExam(@PathVariable("examId") Long examId) {
        examService.deleteExam(examId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 7. GET Exams BY STATUS
     * GET /api/exams/status/{status}
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ExamResponse>> getExamsByStatus(@PathVariable("status") ExamStatus status) {
        List<ExamResponse> responses = examService.getExamsByStatus(status);
        return ResponseEntity.ok(responses);
    }

    /**
     * 8. ADD QUESTION to Exam
     * POST /api/exams/{examId}/questions
     */
    @PostMapping("/{examId}/questions")
    public ResponseEntity<QuestionResponse> addQuestion(
            @PathVariable("examId") Long examId,
            @Valid @RequestBody QuestionRequest request) {
        QuestionResponse response = examService.addQuestionToExam(examId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    /**
     * 9. GET QUESTIONS for Exam
     * GET /api/exams/{examId}/questions
     */
    @GetMapping("/{examId}/questions")
    public ResponseEntity<List<QuestionResponse>> getQuestionsForExam(@PathVariable("examId") Long examId) {
        List<QuestionResponse> questions = examService.getQuestionsByExamId(examId);
        return ResponseEntity.ok(questions);
    }

    /**
     * 10. UPDATE QUESTION
     * PUT /api/exams/questions/update/{questionId}
     */
    @PutMapping("/questions/update/{questionId}")
    public ResponseEntity<QuestionResponse> updateQuestion(
            @PathVariable("questionId") Long questionId,
            @Valid @RequestBody QuestionRequest request) {
        QuestionResponse response = examService.updateQuestion(questionId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 11. DELETE QUESTION
     * DELETE /api/exams/questions/delete/{questionId}
     */
    @DeleteMapping("/questions/delete/{questionId}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable("questionId") Long questionId) {
        examService.deleteQuestion(questionId);
        return ResponseEntity.noContent().build();
    }
}
