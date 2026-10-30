package com.klef.ms.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.klef.ms.sdp.dto.ExamResponse;


@FeignClient(name = "exam-service")//spring boot application name
public interface ExamClient {

    @GetMapping("/exams/displayexambyexamid/{examId}")
    ExamResponse getExamById(@PathVariable Long examId);

}
