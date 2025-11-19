package com.campusconnect.eventservice.client;

import com.campusconnect.eventservice.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

//@FeignClient(name = "user-service", url = "${USER_SERVICE_URL:http://localhost:8081}")
//public interface UserClient {
//	@GetMapping("/api/users/{id}")
//	UserDto getUserById(@PathVariable("id") Long id);
//
//	@GetMapping("/api/users/internal/users/{id}")
//	UserDto getInternalUserById(@PathVariable Long id);
//
//}

@FeignClient(name = "user-service", url = "${USER_SERVICE_URL:http://localhost:8081}")
public interface UserClient {
    // INTERNAL user lookup for microservices
    @GetMapping("/api/internal/users/{id}")
    UserDto getInternalUserById(@PathVariable("id") Long id);
}
