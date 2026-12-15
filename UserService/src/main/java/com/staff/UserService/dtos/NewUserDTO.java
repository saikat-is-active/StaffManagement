package com.staff.UserService.dtos;

import lombok.Data;

import java.time.LocalDate;

@Data
public class NewUserDTO {
    private String firstName;
    private String lastName;
    private String email;
    private String phoneNo;
    private LocalDate dob;
    private String address;
}
