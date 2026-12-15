
package com.staff.AdminService.controller;

import com.staff.AdminService.dto.RequestResponseDto;
import com.staff.AdminService.dto.UserUpdateRequestDto;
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



    @GetMapping("/requests/{status}/{adminId}")
    public ResponseEntity<List<RequestResponseDto>> getAllRequests(
            @PathVariable String status,
            @PathVariable Long adminId) {

        List<RequestResponseDto> response =
                adminService.getAllRequestWithStatus(status, adminId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/approve/{adminId}")
    public ResponseEntity<RequestResponseDto> approveRequest(
            @PathVariable Long adminId,
            @RequestBody UserUpdateRequestDto dto) {

        RequestResponseDto response =
                adminService.approveRequest(adminId,dto);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/reject/{userId}/{adminId}")
    public ResponseEntity<RequestResponseDto> rejectRequest(
            @PathVariable Long userId,
            @PathVariable Long adminId) {

        RequestResponseDto response =
                adminService.rejectRequest(userId, adminId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/disable/user/{userId}/{adminId}")
    public ResponseEntity<String> disableUsersAccount(
            @PathVariable Long userId,
            @PathVariable Long adminId) {


        String res = adminService.DisableUserAccount(userId,adminId);
        return ResponseEntity.ok().body(res);
    }
}
