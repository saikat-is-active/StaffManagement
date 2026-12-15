package com.staff.UserService.dtos;

import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateUserDTO {
    private String firstName;
    private String lastName;
    private String phoneNo;
    private LocalDate dob;
    private String address;
}
