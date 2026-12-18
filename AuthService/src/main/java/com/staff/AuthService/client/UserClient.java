package com.staff.AuthService.client;

import com.staff.AuthService.config.FeignConfig;
import com.staff.AuthService.dto.UserResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(
        name = "UserService",
        url = "http://localhost:8082/api/v1/user",
        configuration = FeignConfig.class
)
public interface UserClient {
    @GetMapping("/get/{userId}")
    UserResponseDto getUserById(@PathVariable("userId") Long userId);

    @PutMapping("/update/status/by/auth/{userId}")
    public void updateAccountStatusByAuth(@PathVariable Long userId);
}
