package com.staff.AuthService.service;

import com.staff.AuthService.dto.AuthResponseDto;
import jakarta.servlet.http.HttpServletResponse;

public interface AuthService {
    AuthResponseDto updatePassword(String email, String password);
    AuthResponseDto Login(String email, String password, HttpServletResponse response);

    AuthResponseDto diableAccount(Long userId,Long adminId);
    AuthResponseDto createUserByAdmin(Long userId,Long adminId);
}
