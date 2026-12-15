package com.staff.UserService.client;

import com.staff.UserService.dtos.RequestResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@FeignClient(name = "AdminService",
url = "http://localhost:8081/api/v1/public")
public interface AdminClient {
    @PostMapping("/request/{userId}")
    public ResponseEntity<RequestResponseDto> createRequest(
            @PathVariable Long userId);
}
