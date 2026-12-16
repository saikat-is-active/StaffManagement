package com.staff.AdminService.controller;

import com.staff.AdminService.dto.RequestResponseDto;
import com.staff.AdminService.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/public")
public class PublicController {
    private final AdminService adminService;

    public PublicController(AdminService adminService) {
        this.adminService = adminService;
    }


    @PostMapping("/request/{userId}")
    @PreAuthorize("""
    hasAuthority('ROLE_registration.create')
    and authentication.token.claims['azp'] == 'user-service-client'
    """)
    public ResponseEntity<RequestResponseDto> createRequest(
            @PathVariable Long userId) {

        RequestResponseDto response = adminService.createEntry(userId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/auth/active/user/{userId}")
    @PreAuthorize("""
    hasAuthority('ROLE_status.active')
    and authentication.token.claims['azp'] == 'auth-service-client'
    """)
    public void updateAccountStatusToActive(@PathVariable Long userId){
        adminService.updateAccountStatus(userId);
    }

}
