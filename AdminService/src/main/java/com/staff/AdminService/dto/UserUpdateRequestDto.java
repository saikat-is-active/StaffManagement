package com.staff.AdminService.dto;

import com.staff.AdminService.enums.Department;
import com.staff.AdminService.enums.Designation;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Service;


@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserUpdateRequestDto {
    private Long userId;
    private Department department;
    private Designation designation;
    private String status;
}
