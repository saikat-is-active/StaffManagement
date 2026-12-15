package com.staff.AdminService.controller;

import com.staff.AdminService.dto.RequestResponseDto;
import com.staff.AdminService.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/v1/public")
public class PublicController {
    private final AdminService adminService;

    public PublicController(AdminService adminService) {
        this.adminService = adminService;
    }


    @PostMapping("/request/{userId}")
    public ResponseEntity<RequestResponseDto> createRequest(
            @PathVariable Long userId) {

        RequestResponseDto response = adminService.createEntry(userId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
}
