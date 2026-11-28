package com.klef.ms.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.klef.ms.configuration.FeignConfig;
import com.klef.ms.dto.SubmissionResponse;
import com.klef.ms.entity.SubmissionStatus;

@FeignClient(name = "submission-service", configuration = FeignConfig.class)
public interface SubmissionClient {

    @GetMapping("/submission/allsubmissions")
    List<SubmissionResponse> getAllSubmissions();

    @GetMapping("/submission/submissionsbyid/{submissionId}")
    SubmissionResponse getSubmissionById(@PathVariable("submissionId") Long submissionId);

    @PutMapping("/submission/updatestatus/{submissionId}")
    SubmissionResponse updateSubmissionStatus(
            @PathVariable("submissionId") Long submissionId,
            @RequestParam("status") SubmissionStatus status);
}
