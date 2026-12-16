package com.staff.UserService.service;

import com.staff.UserService.dtos.UpdateUserDTO;
import com.staff.UserService.dtos.UserUpdateRequestDto;
import com.staff.UserService.dtos.NewUserDTO;
import com.staff.UserService.dtos.UserUpdateRequestDto;
import com.staff.UserService.model.User;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    User getUserById(Long id);
    boolean createNewUser(NewUserDTO newUserDTO);
    boolean updateByAdmin(long adminId, UserUpdateRequestDto updateRequestDto);
    boolean updateByUser(long userId, UpdateUserDTO updateUserDTO);

    void updateUserStatusByAuthService(Long userId);
}
