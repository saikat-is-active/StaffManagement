package com.staff.UserService.repository;

import com.staff.UserService.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User,Long> {
    User findByEmail(String email);

//    boolean existsByIdAndKeycloakUserId(Long userId, String keycloakUserId);
}
