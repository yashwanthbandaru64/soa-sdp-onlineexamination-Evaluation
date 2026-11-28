package com.klef.ms.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.klef.ms.configuration.FeignConfig;
import com.klef.ms.dto.ExamResponse;

@FeignClient(name = "exam-service", configuration = FeignConfig.class)
public interface ExamClient {

    @GetMapping("/exams/internal/displayexambyexamid/{examId}")
    ExamResponse getExamWithAnswersById(@PathVariable("examId") Long examId);
}
