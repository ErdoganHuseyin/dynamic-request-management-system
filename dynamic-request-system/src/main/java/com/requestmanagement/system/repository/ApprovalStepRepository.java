package com.requestmanagement.system.repository;

import com.requestmanagement.system.entity.ApprovalStep;
import com.requestmanagement.system.entity.enums.ApprovalStepStatus;
import com.requestmanagement.system.entity.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApprovalStepRepository extends JpaRepository<ApprovalStep,Long> {
    List<ApprovalStep> findByRequiredRoleInAndStatus(List<RoleName> roles, ApprovalStepStatus status);
    List<ApprovalStep> findByAssignedApproverIdAndStatus(Long assignedApproverId, ApprovalStepStatus status);

}
