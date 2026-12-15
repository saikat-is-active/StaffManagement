package com.staff.AdminService.dto;

import com.staff.AdminService.enums.Department;
import com.staff.AdminService.enums.Designation;
import com.staff.AdminService.enums.Role;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserResponseDto {

    private Long userId;
    private String userName;
    private String email;

    private Department department;
    private Designation designation;
    private Role role;
}
