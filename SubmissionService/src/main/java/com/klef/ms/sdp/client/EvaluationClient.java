package com.klef.ms.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.klef.ms.sdp.configuration.FeignConfig;
import com.klef.ms.sdp.dto.EvaluationResponse;

@FeignClient(name = "evaluation-service", configuration = FeignConfig.class)
public interface EvaluationClient {

    @PostMapping("/evaluation/evaluate/{submissionId}")
    EvaluationResponse evaluateSubmission(@PathVariable("submissionId") Long submissionId);
}
