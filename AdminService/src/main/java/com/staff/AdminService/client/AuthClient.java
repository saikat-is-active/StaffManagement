package com.staff.AdminService.client;


import com.staff.AdminService.config.FeignConfig;
import com.staff.AdminService.dto.AuthResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(
        name = "AuthService",
        url = "http://localhost:8083/api/v1/auth",
        configuration = FeignConfig.class
)
public interface AuthClient {
    @PutMapping("/disable/by/admin/{userId}/{adminId}")
    void updateUserByAdmin(@PathVariable Long userId,@PathVariable Long adminId);

    @PostMapping("/create/by/admin/{userId}/{adminId}")
    AuthResponseDto createAuthAccount(
            @PathVariable Long userId,@PathVariable Long adminId
    );
}
