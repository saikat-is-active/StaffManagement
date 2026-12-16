package com.staff.AdminService.client;


import com.staff.AdminService.config.FeignConfig;
import com.staff.AdminService.dto.UserResponseDto;
import com.staff.AdminService.dto.UserUpdateRequestDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "UserService",
        url = "http://localhost:8082/api/v1",
        configuration = FeignConfig.class
)
public interface UserClient {
    @GetMapping("/user/get/{userId}")
    UserResponseDto getUserById(@PathVariable Long userId);

    @PutMapping("/user/update/by/admin/{adminId}")
    UserResponseDto updateUserByAdmin(@PathVariable Long adminId, @RequestBody UserUpdateRequestDto userUpdateRequestDto);
}
