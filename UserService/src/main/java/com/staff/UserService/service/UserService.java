package com.staff.UserService.service;

import com.staff.UserService.dtos.UserUpdateRequestDto;
import com.staff.UserService.dtos.NewUserDTO;
import com.staff.UserService.dtos.UserUpdateRequestDto;
import com.staff.UserService.model.User;
import org.springframework.stereotype.Service;

@Service
public interface UserService {
    User getUserById(long id);
    boolean createNewUser(NewUserDTO newUserDTO);
    boolean updateByAdmin(UserUpdateRequestDto updateRequestDto);
    boolean updateByUser();
}
