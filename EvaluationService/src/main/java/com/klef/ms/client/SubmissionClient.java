package com.klef.ms.client;

import java.util.List;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import com.klef.ms.dto.SubmissionResponse;

@FeignClient(name = "submission-service")
public interface SubmissionClient {
	
	@GetMapping("/submission/allsubmissions")
	List<SubmissionResponse> getAllSubmissions();

}
