package com.staff.AuthService.mapper;

import com.staff.AuthService.dto.AuthResponseDto;
import com.staff.AuthService.model.Auth;

public class AuthMapper {
    public static AuthResponseDto toDto(Auth auth, String accessToken) {
        AuthResponseDto authResponseDto = new AuthResponseDto();
        authResponseDto.setEmail(auth.getEmail());
        authResponseDto.setUserId(auth.getUserId());
        authResponseDto.setRole(auth.getRole().toString());
        authResponseDto.setAccountStatus(auth.getAccountStatus().toString());
        authResponseDto.setAccessToken(accessToken);
        return authResponseDto;
    }
}
