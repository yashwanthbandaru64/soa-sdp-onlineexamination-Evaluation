package com.klef.ms.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.klef.ms.sdp.configuration.FeignConfig;
import com.klef.ms.sdp.dto.UserResponse;

@FeignClient(name = "user-service",
configuration = FeignConfig.class)
public interface UserClient {
	@GetMapping("/user/display/{id}")   //feign request
	UserResponse getUserById(@PathVariable Long id);

}
