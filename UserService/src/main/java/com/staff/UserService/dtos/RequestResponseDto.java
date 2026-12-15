package com.staff.UserService.dtos;

import com.staff.UserService.enums.Department;
import com.staff.UserService.enums.Designation;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RequestResponseDto {
    private Long userId;
    private String userName;
    private String email;

    private Department department;
    private Designation designation;

    private String accountStatus;
    private LocalDateTime updatedAt;
}
