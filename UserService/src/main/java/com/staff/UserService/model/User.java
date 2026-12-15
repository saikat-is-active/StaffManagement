package com.staff.UserService.model;

import com.staff.UserService.enums.AccountStatus;
import com.staff.UserService.enums.Department;
import com.staff.UserService.enums.Designation;
import com.staff.UserService.enums.UserRole;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;

@Entity
@Table(name = "user_table")
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(unique = true)
    private String username;

    @Column (nullable = false)
    private String firstName;
    @Column(nullable = false)
    private String lastName;

    @Column(unique = true)
    private String employeeId;
    @Column(nullable = false, unique = true)
    private String email;
    @Column(nullable = false)
    private String phone;
    @Column
    private LocalDate dob;
    @Column
    private String address;
    @Column
    @Enumerated(EnumType.STRING)
    private Department department;
    @Column
    @Enumerated(EnumType.STRING)
    private Designation designation;
    @Column
    @Enumerated(EnumType.STRING)
    private AccountStatus status;
    @Column
    @Enumerated(EnumType.STRING)
    private UserRole role;
    @Column
    private LocalDate createdAt;
    @Column
    private LocalDate updatedAt;
}
