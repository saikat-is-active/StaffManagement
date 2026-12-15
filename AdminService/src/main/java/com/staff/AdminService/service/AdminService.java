package com.staff.AdminService.service;

import com.staff.AdminService.dto.RequestResponseDto;

import java.util.List;

public interface AdminService {
    List<RequestResponseDto> getAllRequestWithStatus(String status, Long adminId);
    RequestResponseDto approveRequest(Long userId, Long adminId);
    RequestResponseDto rejectRequest(Long userId, Long adminId);
    RequestResponseDto createEntry(Long userId);
    String DisableUserAccount(Long userId, Long adminId);
}
