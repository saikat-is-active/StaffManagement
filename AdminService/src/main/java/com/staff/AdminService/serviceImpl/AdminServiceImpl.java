package com.staff.AdminService.serviceImpl;

import com.staff.AdminService.client.AuthClient;
import com.staff.AdminService.client.UserClient;
import com.staff.AdminService.dto.AuthResponseDto;
import com.staff.AdminService.dto.RequestResponseDto;
import com.staff.AdminService.dto.UserResponseDto;
import com.staff.AdminService.dto.UserUpdateRequestDto;
import com.staff.AdminService.enums.Role;
import com.staff.AdminService.enums.Status;
import com.staff.AdminService.model.RequestEntries;
import com.staff.AdminService.repo.RequestEntryRepo;
import com.staff.AdminService.service.AdminService;
import com.staff.AdminService.utils.KeyCloakUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class AdminServiceImpl implements AdminService {
    private final RequestEntryRepo requestEntryRepo;
    private final UserClient userClient;
    private final AuthClient authClient;
    public AdminServiceImpl(RequestEntryRepo requestEntryRepo,UserClient userClient,AuthClient authClient){
        this.requestEntryRepo = requestEntryRepo;
        this.userClient = userClient;
        this.authClient = authClient;
    }


    @Override
    public List<RequestResponseDto> getAllRequestWithStatus(String status, Long adminId) {

        UserResponseDto user = userClient.getUserById(adminId);
        if(!user.getRole().equals(Role.ADMIN)){
            throw new RuntimeException("User is not permitted for this action");
        }

        Status checkedStatus = Status.valueOf(status.toUpperCase());
        List<RequestEntries> list = requestEntryRepo.findAllByStatus(checkedStatus);


        return convertToDto(list);
    }

    @Override
    public RequestResponseDto approveRequest(Long adminId, UserUpdateRequestDto dto) {
        UserResponseDto admin = userClient.getUserById(adminId);
        if(!admin.getRole().equals(Role.ADMIN)){
            throw new RuntimeException("User is not permitted for this action");
        }

        UserResponseDto user = userClient.getUserById(dto.getUserId());
        if(!user.getRole().equals(Role.USER)){
            throw new RuntimeException("User is not valid");
        }


        KeyCloakUtil.registerWithKeyCloak();


        RequestEntries re = requestEntryRepo.findByUserId(dto.getUserId());
        re.setStatus(Status.APPROVED);
        re.setUpdatedAt(LocalDateTime.now());

        requestEntryRepo.save(re);

        AuthResponseDto authResponseDto = authClient.createAuthAccount(dto.getUserId(),adminId);
        if(authResponseDto == null){
            throw new RuntimeException("Error occur in auth client");
        }

        UserUpdateRequestDto updateRequestDto = new UserUpdateRequestDto();
        updateRequestDto.setUserId(dto.getUserId());
        updateRequestDto.setDepartment(dto.getDepartment());
        updateRequestDto.setDesignation(dto.getDesignation());
        updateRequestDto.setStatus("PASSWORD_SET_UP_PENDING");


        userClient.updateUserByAdmin(adminId,updateRequestDto);
        UserResponseDto checkUser = userClient.getUserById(dto.getUserId());

        return toRequestResponseDto(checkUser,re);
    }

    @Override
    public RequestResponseDto rejectRequest(Long userId, Long adminId) {
        UserResponseDto user = userClient.getUserById(adminId);
        if(!user.getRole().equals(Role.ADMIN)){
            throw new RuntimeException("User is not permitted for this action");
        }

        RequestEntries re = requestEntryRepo.findByUserId(userId);
        if(re == null){
            throw new RuntimeException("User id not found");
        }

        re.setUpdatedAt(LocalDateTime.now());
        re.setStatus(Status.REJECTED);

        requestEntryRepo.save(re);

        UserUpdateRequestDto dto = new UserUpdateRequestDto();
        dto.setUserId(userId);
        dto.setStatus("REJECTED");
        userClient.updateUserByAdmin(adminId,dto);

        UserResponseDto checkUser = userClient.getUserById(re.getUserId());

        return toRequestResponseDto(checkUser,re);
    }

    @Override
    public RequestResponseDto createEntry(Long userId) {
        UserResponseDto user = userClient.getUserById(userId);

        if (user.getRole() != null && !"USER".equals(user.getRole().name())) {
            throw new RuntimeException("Id does not belong to a user");
        }

        RequestEntries re = new RequestEntries();
        re.setUserId(userId);
        re.setUpdatedAt(LocalDateTime.now());

        RequestEntries newRe = requestEntryRepo.save(re);

        return toRequestResponseDto(user, newRe);
    }

    @Override
    public String DisableUserAccount(Long userId, Long adminId) {
        UserResponseDto admin = userClient.getUserById(adminId);
        if(!admin.getRole().equals(Role.ADMIN)){
            throw new RuntimeException("User is not permitted for this action");
        }

        UserResponseDto user = userClient.getUserById(userId);
        if(!user.getRole().equals(Role.USER)){
            throw new RuntimeException("User not found");
        }

        UserUpdateRequestDto request = new UserUpdateRequestDto();
        request.setUserId(user.getId());
        request.setDepartment(user.getDepartment());
        request.setDesignation(user.getDesignation());
        request.setStatus("INACTIVE");

        userClient.updateUserByAdmin(adminId,request);
        authClient.updateUserByAdmin(userId,adminId);

        RequestEntries entry = requestEntryRepo.findByUserId(userId);
        entry.setStatus(Status.INACTIVE);
        entry.setUpdatedAt(LocalDateTime.now());

        requestEntryRepo.save(entry);

        return "User with email : "+user.getEmail()+" account inactivate successfully";
    }

    @Override
    public void updateAccountStatus(Long userId) {
        UserResponseDto user = userClient.getUserById(userId);
        if (user.getRole() != null && !"USER".equals(user.getRole().name())) {
            throw new RuntimeException("Id does not belong to a user");
        }

        RequestEntries re = requestEntryRepo.findByUserId(userId);
        if(re == null) throw new RuntimeException("Id not belong in request entries");

        re.setStatus(Status.ACTIVE);
        requestEntryRepo.save(re);
    }

    private RequestResponseDto toRequestResponseDto(UserResponseDto user, RequestEntries newRe) {
        RequestResponseDto response = new RequestResponseDto();

        response.setUserId(user.getId());
        response.setDepartment(user.getDepartment());
        response.setDesignation(user.getDesignation());
        response.setAccountStatus(newRe.getStatus());
        response.setEmail(user.getEmail());
        response.setUpdatedAt(newRe.getUpdatedAt());
        response.setUserName(user.getUsername());
        return response;
    }

    private List<RequestResponseDto> convertToDto(List<RequestEntries> list){
        List<RequestResponseDto> res = new ArrayList<>();

        for(RequestEntries rq : list){
            if(rq.getUserId() != null){
                UserResponseDto dto = userClient.getUserById(rq.getUserId());
                System.out.println("Inside : "+dto);
                if(dto != null){
                    RequestResponseDto response = toRequestResponseDto(dto, rq);
                    res.add(response);
                }
            }
        }

        return res;
    }

}
