package com.staff.AuthService.service;

import com.staff.AuthService.dto.AuthResponseDto;

public interface AuthService {
    AuthResponseDto updatePassword(String email, String password);
    AuthResponseDto Login(String email, String password);

    AuthResponseDto diableAccount(String email,Long adminId);
    AuthResponseDto createUserByAdmin(Long userId,Long adminId);
}
