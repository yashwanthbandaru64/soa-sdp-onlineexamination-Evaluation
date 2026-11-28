package com.klef.ms.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.dto.EvaluationRequest;
import com.klef.ms.dto.EvaluationResponse;
import com.klef.ms.service.EvaluationService;

import jakarta.validation.Valid;

@RestController
@CrossOrigin("*")
@Validated
@RequestMapping("/evaluation")
public class EvaluationController {

    @Autowired
    private EvaluationService service;

    @Value("${server.port}")
    private String port;

    @GetMapping("/")
    public String home() {
        return "Evaluation Service Project";
    }

    @GetMapping("/instance")
    public String instance() {
        return "Evaluation Service instance running on port: " + port;
    }

    @PostMapping("/evaluate/{submissionId}")
    public ResponseEntity<EvaluationResponse> evaluateSubmission(@PathVariable("submissionId") Long submissionId) {
        return new ResponseEntity<>(service.evaluateSubmission(submissionId), HttpStatus.CREATED);
    }

    @PostMapping("/add")
    public ResponseEntity<EvaluationResponse> addEvaluation(
            @Valid @RequestBody EvaluationRequest request) {
        return new ResponseEntity<>(service.addEvaluation(request), HttpStatus.CREATED);
    }

    @GetMapping("/displayall")
    public ResponseEntity<List<EvaluationResponse>> displayAllEvaluations() {
        return ResponseEntity.ok(service.getAllEvaluations());
    }

    @GetMapping("/display/{id}")
    public ResponseEntity<EvaluationResponse> displayEvaluationById(@PathVariable("id") Long id) {
        return ResponseEntity.ok(service.getEvaluationById(id));
    }

    @GetMapping("/submission/{submissionId}")
    public ResponseEntity<EvaluationResponse> getEvaluationBySubmissionId(
            @PathVariable("submissionId") Long submissionId) {
        return ResponseEntity.ok(service.getEvaluationBySubmissionId(submissionId));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<EvaluationResponse>> getEvaluationsByStudentId(
            @PathVariable("studentId") Long studentId) {
        return ResponseEntity.ok(service.getEvaluationsByStudentId(studentId));
    }

    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<EvaluationResponse>> getEvaluationsByExamId(
            @PathVariable("examId") Long examId) {
        return ResponseEntity.ok(service.getEvaluationsByExamId(examId));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<EvaluationResponse> updateEvaluation(
            @PathVariable("id") Long id,
            @Valid @RequestBody EvaluationRequest request) {
        return ResponseEntity.ok(service.updateEvaluation(id, request));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteEvaluation(@PathVariable("id") Long id) {
        service.deleteEvaluation(id);
        return ResponseEntity.ok("Evaluation deleted successfully");
    }
}
