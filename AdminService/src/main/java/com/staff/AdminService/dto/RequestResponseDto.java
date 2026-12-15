package com.staff.AdminService.dto;

import com.staff.AdminService.enums.Department;
import com.staff.AdminService.enums.Designation;
import com.staff.AdminService.enums.Status;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class RequestResponseDto {
    private Long userId;
    private String userName;
    private String email;

    private Department department;
    private Designation designation;

    private Status accountStatus;
    private LocalDateTime updatedAt;
}
