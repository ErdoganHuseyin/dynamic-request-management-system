package com.requestmanagement.system.repository;

import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ExpenseRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRequestRepository extends JpaRepository<ExpenseRequest,Long> {
    List<ExpenseRequest> findByRequester(AppUser requester);
}
