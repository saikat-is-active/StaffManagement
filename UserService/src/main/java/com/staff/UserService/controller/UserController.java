package com.staff.UserService.controller;

import com.staff.UserService.dtos.NewUserDTO;
import com.staff.UserService.dtos.UpdateUserDTO;
import com.staff.UserService.dtos.UserUpdateRequestDto;
import com.staff.UserService.model.User;
import com.staff.UserService.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/user")
public class UserController {
    private final UserService userService;

    @PostMapping("/registration")
    public ResponseEntity<?> createNewUser(@RequestBody NewUserDTO newUserDTO)
    {
        if(userService.createNewUser(newUserDTO))
        {
            return new ResponseEntity<>(HttpStatus.CREATED);
        }
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @GetMapping("/get/{id}")
    @PreAuthorize(
            "@userAuthorizationService.canAccessUser(#userId, authentication)"
    )
    public ResponseEntity<User> getUSerByID(@PathVariable Long id)
    {
        User user = userService.getUserById(id);
        return ResponseEntity.ok().body(user);
    }

    @PutMapping("/update/by/admin/{adminId}")
    @PreAuthorize("""
    hasAuthority('ROLE_user.approve')
    and @userAuthorizationService.isAdminService(authentication)
    """)
    public ResponseEntity<?> updateUserByAdmin(@PathVariable long adminId, @RequestBody UserUpdateRequestDto updateRequestDto)
    {
        if(userService.updateByAdmin(adminId, updateRequestDto))
        {
            return new ResponseEntity<>(HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @PutMapping("/update/{userId}")
    public ResponseEntity<?> updateDetails(@PathVariable long userId, @RequestBody UpdateUserDTO updateUserDTO)
    {
        if (userService.updateByUser(userId, updateUserDTO))
        {
            return new ResponseEntity<>(HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
    }
    @PutMapping("/update/status/by/auth/{userId}")
    @PreAuthorize("""
    hasAuthority('ROLE_account-status-update')
    and @userAuthorizationService.isAuthService(authentication)
    """)
    public void updateAccountStatusByAuth(@PathVariable Long userId){
        userService.updateUserStatusByAuthService(userId);
    }
}
