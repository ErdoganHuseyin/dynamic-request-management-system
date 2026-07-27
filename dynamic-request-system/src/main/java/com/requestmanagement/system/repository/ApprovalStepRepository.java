package com.requestmanagement.system.repository;

import com.requestmanagement.system.entity.ApprovalStep;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApprovalStepRepository extends JpaRepository<ApprovalStep,Long> {
}
