package com.requestmanagement.system.repository;

import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest,Long> {
    List<LeaveRequest> findByRequester(AppUser requester);
}
