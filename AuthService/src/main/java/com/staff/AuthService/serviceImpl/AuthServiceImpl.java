package com.staff.AuthService.serviceImpl;

import com.staff.AuthService.dto.AuthResponseDto;
import com.staff.AuthService.enums.AccountStatus;
import com.staff.AuthService.mapper.AuthMapper;
import com.staff.AuthService.model.Auth;
import com.staff.AuthService.repo.AuthRepo;
import com.staff.AuthService.service.AuthService;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    private final AuthRepo authRepo;
    public AuthServiceImpl(AuthRepo authRepo) {
        this.authRepo = authRepo;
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
        return AuthMapper.toDto(authRepo.save(auth));
    }

    @Override
    public AuthResponseDto Login(String email, String password) {
        if(!checkAccountExists(email)){
            throw new RuntimeException("Account does not exist with this email : "+email);
        }

        Auth auth = authRepo.findByEmail(email);

        if(!auth.getPassword().equals(password)){
            throw new RuntimeException("Password does not match with this email : "+email);
        }
        return AuthMapper.toDto(auth);
    }

    @Override
    public AuthResponseDto diableAccount(String email) {
        if(!checkAccountExists(email)){
            throw new RuntimeException("Account does not exist with this email : "+email);
        }

        Auth auth = authRepo.findByEmail(email);
        auth.setAccountStatus(AccountStatus.INACTIVE);
        return AuthMapper.toDto(authRepo.save(auth));
    }

    @Override
    public AuthResponseDto updateStatusByAdmin(Long userId,Long adminId){

        return null;
    }

    private boolean checkAccountExists(String email) {
        return authRepo.existsByEmail(email);
    }
}
