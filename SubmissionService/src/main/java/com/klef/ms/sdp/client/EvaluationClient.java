package com.klef.ms.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "evaluation-service", path = "/api/evaluations")
public interface EvaluationClient {

    @PostMapping("/process")
    ResponseEntity<Object> triggerEvaluation(@RequestBody Object evaluationPayload);
}
