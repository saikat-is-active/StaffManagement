
package com.staff.AdminService.controller;

import com.staff.AdminService.dto.RequestResponseDto;
import com.staff.AdminService.service.AdminService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }



    @GetMapping("/requests/{status}")
    public ResponseEntity<List<RequestResponseDto>> getAllRequests(
            @PathVariable String status,
            @RequestParam Long adminId) {

        List<RequestResponseDto> response =
                adminService.getAllRequestWithStatus(status, adminId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/approve/{userId}")
    public ResponseEntity<RequestResponseDto> approveRequest(
            @PathVariable Long userId,
            @RequestParam Long adminId) {

        RequestResponseDto response =
                adminService.approveRequest(userId, adminId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/reject/{userId}")
    public ResponseEntity<RequestResponseDto> rejectRequest(
            @PathVariable Long userId,
            @RequestParam Long adminId) {

        RequestResponseDto response =
                adminService.rejectRequest(userId, adminId);

        return ResponseEntity.ok(response);
    }
}
