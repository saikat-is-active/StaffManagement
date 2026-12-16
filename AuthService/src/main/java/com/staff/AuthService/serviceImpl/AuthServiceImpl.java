package com.staff.AuthService.serviceImpl;

import com.staff.AuthService.client.AdminClient;
import com.staff.AuthService.client.UserClient;
import com.staff.AuthService.dto.AuthResponseDto;
import com.staff.AuthService.dto.UserResponseDto;
import com.staff.AuthService.enums.AccountStatus;
import com.staff.AuthService.enums.Role;
import com.staff.AuthService.mapper.AuthMapper;
import com.staff.AuthService.model.Auth;
import com.staff.AuthService.repo.AuthRepo;
import com.staff.AuthService.service.AuthService;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    private final AuthRepo authRepo;
    private final UserClient userClient;
    private final AdminClient adminClient;
    public AuthServiceImpl(AuthRepo authRepo, UserClient userClient,AdminClient adminClient) {
        this.authRepo = authRepo;
        this.userClient = userClient;
        this.adminClient = adminClient;
    }

    @Override
    public AuthResponseDto updatePassword(String email, String password) {
        if(!checkAccountExists(email)){
            throw new RuntimeException("Account does not exist with this email : "+email);
        }

        Auth auth = authRepo.findByEmail(email);
        if (auth.getAccountStatus() != AccountStatus.PASSWORD_SET_UP_REQUIRED) {
            throw new RuntimeException("Password setup is not allowed for this account");
        }
        auth.setPassword(password);
        auth.setAccountStatus(AccountStatus.ACTIVE);

        adminClient.updateAccountOfUserInRequestEntry(auth.getUserId());
        userClient.updateAccountStatusByAuth(auth.getUserId());

        return AuthMapper.toDto(authRepo.save(auth));
    }

    @Override
    public AuthResponseDto Login(String email, String password) {
        if(!checkAccountExists(email)){
            throw new RuntimeException("Account does not exist with this email : "+email);
        }

        Auth auth = authRepo.findByEmail(email);
        if(auth.getAccountStatus().equals(AccountStatus.INACTIVE)){
            throw new RuntimeException("Account is no longer active");
        }
        if(!auth.getPassword().equals(password)){
            throw new RuntimeException("Password does not match with this email : "+email);
        }
        return AuthMapper.toDto(auth);
    }

    @Override
    public AuthResponseDto diableAccount(Long userId, Long adminId) {

        UserResponseDto admin = userClient.getUserById(adminId);
        if(!admin.getRole().equals(Role.ADMIN)){
            throw new RuntimeException("User is not permitted to do the changes");
        }

        UserResponseDto user = userClient.getUserById(userId);
        if(!user.getRole().equals(Role.USER)){
            throw new RuntimeException("User is not valid");
        }

        Auth auth = authRepo.findByUserId(userId);
        System.out.println("Come to auth");
        if(auth == null) return null;

        auth.setAccountStatus(AccountStatus.INACTIVE);
        return AuthMapper.toDto(authRepo.save(auth));
    }

    @Override
    public AuthResponseDto createUserByAdmin(Long userId, Long adminId) {
        UserResponseDto response = userClient.getUserById(adminId);
        if(!response.getRole().equals(Role.ADMIN)){
            throw new RuntimeException("User is not permitted to do the changes");
        }
        UserResponseDto userDto = userClient.getUserById(userId);
        if(userDto == null || !userDto.getRole().equals(Role.USER)){
            throw new RuntimeException("User id is not valid");
        }

        Auth auth = new Auth();
        auth.setUserId(userId);
        auth.setEmail(userDto.getEmail());
        auth.setRole(Role.USER);
        auth.setAccountStatus(AccountStatus.PASSWORD_SET_UP_REQUIRED);

        return AuthMapper.toDto(authRepo.save(auth));
    }

    private boolean checkAccountExists(String email) {
        return authRepo.existsByEmail(email);
    }
}
