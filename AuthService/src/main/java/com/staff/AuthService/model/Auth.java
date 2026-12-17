
package com.staff.AuthService.model;

import com.staff.AuthService.enums.AccountStatus;
import com.staff.AuthService.enums.Role;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "auth")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Auth {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "User ID is required")
    @Positive(message = "User ID must be positive")
    @Column(nullable = false, unique = true)
    private Long userId;

//    @Size(min = 8, max = 100, message = "Password must contain between 8 and 100 characters")
//    private String password;

    @Email(message = "Enter a valid email address")
    private String email;

    @Column
    private String keycloakId;

    @NotNull(message = "Role is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @NotNull(message = "Account status is required")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus accountStatus = AccountStatus.PASSWORD_SET_UP_REQUIRED;
}
