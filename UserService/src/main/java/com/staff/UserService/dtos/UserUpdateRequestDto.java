package com.staff.UserService.dtos;

import com.staff.UserService.enums.Department;
import com.staff.UserService.enums.Designation;
import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class UserUpdateRequestDto {
    private Long userId;
    private Department department;
    private Designation designation;
    private String status;
}
