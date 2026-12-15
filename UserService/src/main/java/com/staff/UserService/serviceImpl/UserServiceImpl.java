package com.staff.UserService.serviceImpl;

import com.staff.UserService.client.UserServiceClient;
import com.staff.UserService.dtos.UserUpdateRequestDto;
import com.staff.UserService.dtos.NewUserDTO;
import com.staff.UserService.dtos.UserUpdateRequestDto;
import com.staff.UserService.enums.AccountStatus;
import com.staff.UserService.enums.UserRole;
import com.staff.UserService.errorHandler.UserAlreadyExistException;
import com.staff.UserService.errorHandler.UserNotFoundException;
import com.staff.UserService.model.User;
import com.staff.UserService.repository.UserRepository;
import com.staff.UserService.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final UserServiceClient client;

    public User getUserById(long id)
    {
        return userRepository.findById(id).orElseThrow(()-> new UserNotFoundException("User Not Found!"));
    }

    public boolean createNewUser(NewUserDTO newUserDTO)
    {
        if(userRepository.findByEmail(newUserDTO.getEmail())!=null)
        {
            throw new UserAlreadyExistException("An User Already Exist With Entered Email!");
        }
        User user = new User();
        user.setFirstName(newUserDTO.getFirstName());
        user.setLastName(user.getLastName());
        user.setRole(UserRole.USER);
        user.setEmail(newUserDTO.getEmail());
        user.setCreatedAt(LocalDate.now());
        user.setAddress(newUserDTO.getAddress());
        user.setDob(newUserDTO.getDob());
        user.setPhone(newUserDTO.getPhoneNo());
        user.setStatus(AccountStatus.PASSWORD_SET_UP_PENDING);
        User response = userRepository.save(user);
        if(response!=null)
        {
            client.createRequest(response.getId());
            return true;
        }
        return false;
    }
    public boolean updateByAdmin(UserUpdateRequestDto updateRequestDto)
    {
        User user = userRepository.findById(updateRequestDto.getUserId()).orElseThrow(() -> new UserNotFoundException("User Not Found!"));
        user.setStatus(AccountStatus.valueOf(updateRequestDto.getStatus()));
        user.setDepartment(updateRequestDto.getDepartment());
        user.setDesignation(updateRequestDto.getDesignation());
        User response = userRepository.save(user);
        if(response!=null)
        {
            return true;
        }
        return false;
    }
    public boolean updateByUser(){return true;}
}
