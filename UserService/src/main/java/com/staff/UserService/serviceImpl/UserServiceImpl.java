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

    public User getUserById(Long id)
    {
        User user = userRepository.findById(id)
                .orElseThrow(()-> new UserNotFoundException("User Not Found!"));

        System.out.println(user);
        return user;
    }

    public boolean createNewUser(NewUserDTO newUserDTO)
    {
        if(userRepository.findByEmail(newUserDTO.getEmail())!=null)
        {
            throw new UserAlreadyExistException("An User Already Exist With Entered Email!");
        }
        User user = new User();
        user.setFirstName(newUserDTO.getFirstName());
        user.setLastName(newUserDTO.getLastName());
        user.setRole(UserRole.USER);
        user.setEmail(newUserDTO.getEmail());
        user.setCreatedAt(LocalDate.now());
        user.setAddress(newUserDTO.getAddress());
        user.setDob(newUserDTO.getDob());
        user.setPhone(newUserDTO.getPhoneNo());
        user.setStatus(AccountStatus.UNDER_REVIEW);

        User response = userRepository.save(user);

        if(response != null)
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

        user.setStatus(
                AccountStatus.valueOf(updateRequestDto.getStatus())
        );

        user.setDepartment(updateRequestDto.getDepartment());
        user.setDesignation(updateRequestDto.getDesignation());
        user.setUsername(userName);
        user.setEmployeeId("EMP" + employeeNo);

        User response = userRepository.save(user);
        if(response != null)
        {
            return true;
        }
        return false;
    }
    public boolean updateByUser(long userId, UpdateUserDTO updateUserDTO)
    {
        User user = userRepository.findById(userId).orElseThrow(()->new UserNotFoundException("User Not Found!"));
        if (updateUserDTO.getPhoneNo() != null) {
            user.setPhone(updateUserDTO.getPhoneNo());
        }

        if (updateUserDTO.getAddress() != null) {
            user.setAddress(updateUserDTO.getAddress());
        }

        if (updateUserDTO.getFirstName() != null) {
            user.setFirstName(updateUserDTO.getFirstName());
        }

        if (updateUserDTO.getLastName() != null) {
            user.setLastName(updateUserDTO.getLastName());
        }

        if (updateUserDTO.getDob() != null) {
            user.setDob(updateUserDTO.getDob());
        }
        User response = userRepository.save(user);
        if(response!=null)
        {
            return true;
        }
        return false;
    }

    @Override
    public void updateUserStatusByAuthService(Long userId) {
        User user = userRepository.findById(userId).orElseThrow(()->new UserNotFoundException("User Not Found!"));

        user.setStatus(AccountStatus.ACTIVE);

        userRepository.save(user);
    }
}
