package com.staff.AuthService.client;

import com.staff.AuthService.dto.UserResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(
        name = "UserService",
        url = "http://localhost:8081/api/v1"
)
public interface UserClient {
    @GetMapping("/user/get/{userId}")
    UserResponseDto getUserById(@PathVariable("userId") Long userId);
}
