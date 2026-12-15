package com.staff.UserService.client;

import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "AdminService",
url = "http://localhost:8081")
public interface UserServiceClient {
    
}
