
package com.staff.AuthService.controller;

import com.staff.AuthService.dto.AuthResponseDto;
import com.staff.AuthService.dto.LoginRequestDto;
import com.staff.AuthService.service.AuthService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.ws.rs.Path;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/setup-password")
    public ResponseEntity<AuthResponseDto> updatePassword(
            @RequestBody LoginRequestDto dto) {

        AuthResponseDto response = authService.updatePassword(dto.getEmail(), dto.getPassword());

        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(
            @RequestBody LoginRequestDto dto, HttpServletResponse servletResponse) {

        AuthResponseDto response = authService.Login(dto.getEmail(),dto.getPassword(), servletResponse);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/disable/by/admin/{userId}/{adminId}")
    public ResponseEntity<AuthResponseDto> disableAccount(
            @PathVariable Long userId,
            @PathVariable Long adminId
    ) {

        AuthResponseDto response = authService.diableAccount(userId,adminId);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/create/by/admin/{userId}/{adminId}")
    @PreAuthorize("""
        hasAuthority('ROLE_auth.provision')
        and @serviceAuthorization.isAdminService(authentication)
        """)
    public ResponseEntity<AuthResponseDto> createAuthAccount(
            @PathVariable Long userId,
            @PathVariable Long adminId
    ){
        AuthResponseDto dto = authService.createUserByAdmin(userId,adminId);
        return ResponseEntity.ok().body(dto);
    }
}
