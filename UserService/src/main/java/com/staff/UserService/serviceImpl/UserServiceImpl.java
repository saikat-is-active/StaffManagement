package com.staff.UserService.serviceImpl;

import com.staff.UserService.client.AdminClient;
import com.staff.UserService.dtos.UpdateUserDTO;
import com.staff.UserService.dtos.UserUpdateRequestDto;
import com.staff.UserService.dtos.NewUserDTO;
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
    private final AdminClient adminClient;
    private final UserService userService;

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
            adminClient.createRequest(response.getId());
            return true;
        }
        return false;
    }
    public boolean updateByAdmin(long adminId, UserUpdateRequestDto updateRequestDto)
    {
        User user = userRepository.findById(updateRequestDto.getUserId()).orElseThrow(() -> new UserNotFoundException("User Not Found!"));
        int day = user.getDob().getDayOfMonth();
        String userName = user.getFirstName()+user.getId()+day;
        long employeeNo = 2000000+user.getId();
        user.setStatus(AccountStatus.valueOf(updateRequestDto.getStatus()));
        user.setDepartment(updateRequestDto.getDepartment());
        user.setDesignation(updateRequestDto.getDesignation());
        user.setUsername(userName);
        user.setEmployeeId(String.valueOf(employeeNo));
        User response = userRepository.save(user);
        if(response!=null)
        {
            return true;
        }
        return false;
    }
    public boolean updateByUser(long userId, UpdateUserDTO updateUserDTO)
    {
        User user = userRepository.findById(userId).orElseThrow(()->new UserNotFoundException("User Not Found!"));
        user.setPhone(updateUserDTO.getPhoneNo());
        user.setAddress(updateUserDTO.getAddress());
        user.setFirstName(updateUserDTO.getFirstName());
        user.setLastName(updateUserDTO.getLastName());
        user.setDob(updateUserDTO.getDob());
        User response = userRepository.save(user);
        if(response!=null)
        {
            return true;
        }
        return false;
    }
}
