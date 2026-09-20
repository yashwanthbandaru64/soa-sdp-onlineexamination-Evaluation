package com.klef.ms.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "exam-service", path = "/api/exams")
public interface ExamClient {

    /**
     * Assumption: Exam Service endpoint returning exam validation state.
     */
    @GetMapping("/{examId}/validate")
    ResponseEntity<Boolean> validateExam(@PathVariable("examId") Long examId);

    /**
     * Assumption: Exam Service endpoint returning exam details.
     */
    @GetMapping("/{examId}")
    ResponseEntity<Object> getExamById(@PathVariable("examId") Long examId);
}