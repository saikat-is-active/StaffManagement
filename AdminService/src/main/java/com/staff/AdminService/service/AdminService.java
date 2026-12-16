package com.staff.AdminService.service;

import com.staff.AdminService.dto.RequestResponseDto;
import com.staff.AdminService.dto.UserUpdateRequestDto;
import com.staff.AdminService.enums.Department;
import com.staff.AdminService.enums.Designation;

import java.util.List;

public interface AdminService {
    List<RequestResponseDto> getAllRequestWithStatus(String status, Long adminId);
    RequestResponseDto approveRequest(Long adminId,UserUpdateRequestDto dto);
    RequestResponseDto rejectRequest(Long userId, Long adminId);
    RequestResponseDto createEntry(Long userId);
    String DisableUserAccount(Long userId, Long adminId);


    void updateAccountStatus(Long userId);
}
