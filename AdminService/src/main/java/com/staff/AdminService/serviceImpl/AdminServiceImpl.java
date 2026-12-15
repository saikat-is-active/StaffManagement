package com.staff.AdminService.serviceImpl;

import com.staff.AdminService.client.UserClient;
import com.staff.AdminService.dto.RequestResponseDto;
import com.staff.AdminService.dto.UserResponseDto;
import com.staff.AdminService.enums.Role;
import com.staff.AdminService.enums.Status;
import com.staff.AdminService.model.RequestEntries;
import com.staff.AdminService.repo.RequestEntryRepo;
import com.staff.AdminService.service.AdminService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AdminServiceImpl implements AdminService {
    private final RequestEntryRepo requestEntryRepo;
    private final UserClient userClient;
    public AdminServiceImpl(RequestEntryRepo requestEntryRepo,UserClient userClient){
        this.requestEntryRepo = requestEntryRepo;
        this.userClient = userClient;
    }


    @Override
    public List<RequestResponseDto> getAllRequestWithStatus(String status, Long adminId) {

        UserResponseDto user = userClient.getUserById(adminId);
        if(!user.getRole().equals(Role.ADMIN)){
            throw new RuntimeException("User is not permitted for this action");
        }

        Status checkedStatus = Status.valueOf(status);
        List<RequestEntries> list = requestEntryRepo.findAllByStatus(checkedStatus);


        return convertToDto(list);
    }

    @Override
    public RequestResponseDto approveRequest(Long userId, Long adminId) {
        return null;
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
        UserResponseDto checkUser = userClient.getUserById(userId);

        return toRequestResponseDto(checkUser,re);
    }

    @Override
    public RequestResponseDto createEntry(Long userId) {
        UserResponseDto user = userClient.getUserById(userId);
        if(!user.getRole().equals(Role.USER)){
            throw new RuntimeException("Id not belong to a user");
        }

        RequestEntries re = new RequestEntries();
        re.setUserId(userId);
        re.setUpdatedAt(LocalDateTime.now());

        RequestEntries newRe = requestEntryRepo.save(re);

        return toRequestResponseDto(user, newRe);
    }

    private RequestResponseDto toRequestResponseDto(UserResponseDto user, RequestEntries newRe) {
        RequestResponseDto response = new RequestResponseDto();

        response.setUserId(user.getUserId());
        response.setDepartment(user.getDepartment());
        response.setDesignation(user.getDesignation());
        response.setAccountStatus(newRe.getStatus());
        response.setEmail(user.getEmail());
        response.setUpdatedAt(newRe.getUpdatedAt());
        response.setUserName(user.getUserName());
        return response;
    }

    private List<RequestResponseDto> convertToDto(List<RequestEntries> list){
        List<RequestResponseDto> res = new ArrayList<>();

        for(RequestEntries rq : list){
            if(rq.getUserId() != null){
                UserResponseDto dto = userClient.getUserById(rq.getUserId());
                if(dto != null){
                    RequestResponseDto response = toRequestResponseDto(dto, rq);
                    res.add(response);
                }
            }
        }

        return res;
    }

}
