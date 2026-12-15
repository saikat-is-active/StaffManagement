package com.staff.AdminService.repo;

import com.staff.AdminService.enums.Status;
import com.staff.AdminService.model.RequestEntries;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RequestEntryRepo extends JpaRepository<RequestEntries,Long>{
    List<RequestEntries> findAllByStatus(Status status);
    RequestEntries findByUserId(Long userId);
}
