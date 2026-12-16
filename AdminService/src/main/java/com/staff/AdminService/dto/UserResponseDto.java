package com.staff.AdminService.dto;

import com.staff.AdminService.enums.Department;
import com.staff.AdminService.enums.Designation;
import com.staff.AdminService.enums.Role;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class UserResponseDto {

    private Long id;
    private String username;
    private String email;

    private Department department;
    private Designation designation;
    private Role role;
}
