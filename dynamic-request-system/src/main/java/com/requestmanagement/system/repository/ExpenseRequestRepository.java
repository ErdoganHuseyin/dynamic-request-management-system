package com.requestmanagement.system.repository;

import com.requestmanagement.system.entity.ExpenseRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpenseRequestRepository extends JpaRepository<ExpenseRequest,Long> {
}
