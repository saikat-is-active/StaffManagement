package com.staff.AuthService.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;

@FeignClient(
        name = "AdminService",
        url = "http://localhost:8084/api/v1/public"
)
public interface AdminClient {

    @PutMapping("/auth/active/user/{userId}")
    void updateAccountOfUserInRequestEntry(@PathVariable Long userId);
}
