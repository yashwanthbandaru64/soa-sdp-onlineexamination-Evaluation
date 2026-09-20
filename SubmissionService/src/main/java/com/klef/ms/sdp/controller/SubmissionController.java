package com.klef.ms.sdp.controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klef.ms.sdp.dto.SubmissionRequest;
import com.klef.ms.sdp.dto.SubmissionResponse;
import com.klef.ms.sdp.service.SubmissionService;

import jakarta.validation.Valid;


@RestController
//@CrossOrigin("*")
@RequestMapping("/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;

    @Autowired
    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

   
    @PostMapping("/addsubmission")
    public ResponseEntity<SubmissionResponse> createSubmission(@Valid @RequestBody SubmissionRequest request) {
        SubmissionResponse response = submissionService.createSubmission(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

  
    @GetMapping("/allsubmissions")
    public ResponseEntity<List<SubmissionResponse>> getAllSubmissions() {
        List<SubmissionResponse> responses = submissionService.getAllSubmissions();
        return ResponseEntity.ok(responses);
    }

   
    @GetMapping("/submissionbyid/{submissionId}")
    public ResponseEntity<SubmissionResponse> getSubmissionById(@PathVariable("submissionId") Long submissionId) {
        SubmissionResponse response = submissionService.getSubmissionById(submissionId);
        return ResponseEntity.ok(response);
    }

  
    @PutMapping("/update/{submissionId}")
    public ResponseEntity<SubmissionResponse> updateSubmission(
            @PathVariable("submissionId") Long submissionId,
            @Valid @RequestBody SubmissionRequest request) {
        SubmissionResponse response = submissionService.updateSubmission(submissionId, request);
        return ResponseEntity.ok(response);
    }

    
    @DeleteMapping("/deletesubmission/{submissionId}")
    public ResponseEntity<Void> deleteSubmission(@PathVariable("submissionId") Long submissionId) {
        submissionService.deleteSubmission(submissionId);
        return ResponseEntity.noContent().build();
    }

    
    @GetMapping("/submissionbystudentid/{studentId}")
    public ResponseEntity<List<SubmissionResponse>> getSubmissionsByStudent(@PathVariable("studentId") Long studentId) {
        List<SubmissionResponse> responses = submissionService.getSubmissionsByStudent(studentId);
        return ResponseEntity.ok(responses);
    }

  
    @GetMapping("/submissionsbyexamid/{examId}")
    public ResponseEntity<List<SubmissionResponse>> getSubmissionsByExam(@PathVariable("examId") Long examId) {
        List<SubmissionResponse> responses = submissionService.getSubmissionsByExam(examId);
        return ResponseEntity.ok(responses);
    }
}
