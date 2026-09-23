package com.klef.ms.sdp.controller;



import java.util.List;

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
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/submission")
@RequiredArgsConstructor
public class SubmissionController {

    private final SubmissionService submissionService;

   
    @PostMapping("/addsubmission")
    public ResponseEntity<SubmissionResponse> createSubmission(@Valid @RequestBody SubmissionRequest request) {
        SubmissionResponse response = submissionService.createSubmission(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 2. READ ALL SUBMISSIONS
    @GetMapping("/allsubmissions")
    public ResponseEntity<List<SubmissionResponse>> getAllSubmissions() {
        return ResponseEntity.ok(submissionService.getAllSubmissions());
    }

    // 3. READ SUBMISSION BY ID
    @GetMapping("/submissionsbyid/{submissionId}")
    public ResponseEntity<SubmissionResponse> getSubmissionById(@PathVariable("submissionId") Long submissionId) {
        return ResponseEntity.ok(submissionService.getSubmissionById(submissionId));
    }

    // 4. UPDATE SUBMISSION
    @PutMapping("/updatesubmission/{submissionId}")
    public ResponseEntity<SubmissionResponse> updateSubmission(
            @PathVariable("submissionId") Long submissionId,
            @Valid @RequestBody SubmissionRequest request) {
        return ResponseEntity.ok(submissionService.updateSubmission(submissionId, request));
    }

    // 5. DELETE SUBMISSION
    @DeleteMapping("/deletesubmission/{submissionId}")
    public ResponseEntity<Void> deleteSubmission(@PathVariable("submissionId") Long submissionId) {
        submissionService.deleteSubmission(submissionId);
        return ResponseEntity.noContent().build();
    }

    // 6. GET SUBMISSIONS BY STUDENT ID
    @GetMapping("/submissionsbystudentid/{studentId}")
    public ResponseEntity<List<SubmissionResponse>> getSubmissionsByStudent(@PathVariable("studentId") Long studentId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByStudent(studentId));
    }

    // 7. GET SUBMISSIONS BY EXAM ID
    @GetMapping("/submissionsbyexamid/{examId}")
    public ResponseEntity<List<SubmissionResponse>> getSubmissionsByExam(@PathVariable("examId") Long examId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByExam(examId));
    }
}
