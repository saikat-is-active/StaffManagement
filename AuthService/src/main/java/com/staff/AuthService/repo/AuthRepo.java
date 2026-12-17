package com.staff.AuthService.repo;

import com.staff.AuthService.model.Auth;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.lang.ScopedValue;
import java.util.Optional;

@Repository
public interface AuthRepo extends JpaRepository<Auth,Long>{
    Auth findByEmail(String email);
    Auth findByUserId(Long userId);
    boolean existsByEmail(String email);

    Optional<Auth> findByKeycloakId(String keycloakUserId);
}
