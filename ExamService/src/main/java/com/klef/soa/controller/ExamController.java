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
@CrossOrigin("*")
@RequestMapping("/exams")
public class ExamController {

    private final ExamService examService;

    @Autowired
    public ExamController(ExamService examService) {
        this.examService = examService;
    }

   
    @PostMapping("/createexam")
    public ResponseEntity<ExamResponse> createExam(@Valid @RequestBody ExamRequest request) {
        ExamResponse response = examService.createExam(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

   
    @GetMapping("/displayallexams")
    public ResponseEntity<List<ExamResponse>> getAllExams() {
        List<ExamResponse> responses = examService.getAllExams();
        return ResponseEntity.ok(responses);
    }

   
    @GetMapping("/displayexambyexamid/{examId}")
    public ResponseEntity<ExamResponse> getExamById(@PathVariable("examId") Long examId) {
        ExamResponse response = examService.getExamById(examId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/internal/displayexambyexamid/{examId}")
    public ResponseEntity<ExamResponse> getExamWithAnswersById(@PathVariable("examId") Long examId) {
        ExamResponse response = examService.getExamWithAnswersById(examId);
        return ResponseEntity.ok(response);
    }

   
    @GetMapping("/validateexambyexamid/{examId}")
    public ResponseEntity<Boolean> validateExam(@PathVariable("examId") Long examId) {
        Boolean isValid = examService.validateExam(examId);
        return ResponseEntity.ok(isValid);
    }

    
    @PutMapping("/updateexam/{examId}")
    public ResponseEntity<ExamResponse> updateExam(
            @PathVariable("examId") Long examId,
            @Valid @RequestBody ExamRequest request) {
        ExamResponse response = examService.updateExam(examId, request);
        return ResponseEntity.ok(response);
    }

    
    @DeleteMapping("/delete/{examId}")
    public ResponseEntity<Void> deleteExam(@PathVariable("examId") Long examId) {
        examService.deleteExam(examId);
        return ResponseEntity.noContent().build();
    }

   
    @GetMapping("/displayexamsbystatus/{status}")
    public ResponseEntity<List<ExamResponse>> getExamsByStatus(@PathVariable("status") ExamStatus status) {
        List<ExamResponse> responses = examService.getExamsByStatus(status);
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/addquestionsforexam/{examId}")
    public ResponseEntity<QuestionResponse> addQuestion(
            @PathVariable("examId") Long examId,
            @Valid @RequestBody QuestionRequest request) {
        QuestionResponse response = examService.addQuestionToExam(examId, request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

   
    @GetMapping("/displayquestionsbyexamid/{examId}")
    public ResponseEntity<List<QuestionResponse>> getQuestionsForExam(@PathVariable("examId") Long examId) {
        List<QuestionResponse> questions = examService.getQuestionsByExamId(examId);
        return ResponseEntity.ok(questions);
    }

   
    @PutMapping("/updatequestion/{questionId}")
    public ResponseEntity<QuestionResponse> updateQuestion(
            @PathVariable("questionId") Long questionId,
            @Valid @RequestBody QuestionRequest request) {
        QuestionResponse response = examService.updateQuestion(questionId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/deletequestionbyid/{questionId}")
    public ResponseEntity<Void> deleteQuestion(@PathVariable("questionId") Long questionId) {
        examService.deleteQuestion(questionId);
        return ResponseEntity.noContent().build();
    }
}