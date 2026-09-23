package com.klef.ms.sdp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

    // 1. CREATE SUBMISSION (USER or ADMIN)
    @PostMapping("/addsubmission")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<SubmissionResponse> createSubmission(@Valid @RequestBody SubmissionRequest request) {
        SubmissionResponse response = submissionService.createSubmission(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // 2. READ ALL SUBMISSIONS (ADMIN only)
    @GetMapping("/allsubmissions")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SubmissionResponse>> getAllSubmissions() {
        return ResponseEntity.ok(submissionService.getAllSubmissions());
    }

    // 3. READ SUBMISSION BY ID (USER or ADMIN)
    @GetMapping("/submissionsbyid/{submissionId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<SubmissionResponse> getSubmissionById(@PathVariable("submissionId") Long submissionId) {
        return ResponseEntity.ok(submissionService.getSubmissionById(submissionId));
    }

    // 4. UPDATE SUBMISSION (USER or ADMIN)
    @PutMapping("/updatesubmission/{submissionId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<SubmissionResponse> updateSubmission(
            @PathVariable("submissionId") Long submissionId,
            @Valid @RequestBody SubmissionRequest request) {
        return ResponseEntity.ok(submissionService.updateSubmission(submissionId, request));
    }

    // 5. DELETE SUBMISSION (ADMIN only)
    @DeleteMapping("/deletesubmission/{submissionId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteSubmission(@PathVariable("submissionId") Long submissionId) {
        submissionService.deleteSubmission(submissionId);
        return ResponseEntity.noContent().build();
    }

    // 6. GET SUBMISSIONS BY STUDENT ID (USER or ADMIN)
    @GetMapping("/submissionsbystudentid/{studentId}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<List<SubmissionResponse>> getSubmissionsByStudent(@PathVariable("studentId") Long studentId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByStudent(studentId));
    }

    // 7. GET SUBMISSIONS BY EXAM ID (ADMIN only)
    @GetMapping("/submissionsbyexamid/{examId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<SubmissionResponse>> getSubmissionsByExam(@PathVariable("examId") Long examId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByExam(examId));
    }
}
