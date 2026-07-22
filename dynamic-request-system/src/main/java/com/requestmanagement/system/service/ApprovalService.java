package com.requestmanagement.system.service;

import com.requestmanagement.system.dto.request.ApprovalActionDto;
import com.requestmanagement.system.dto.response.PendingApprovalStepResponseDto;
import com.requestmanagement.system.entity.AppUser;

import java.util.List;

public interface ApprovalService {
    void approveStep(Long stepId, AppUser approver, ApprovalActionDto dto);
    void rejectStep(Long stepId,AppUser approver,ApprovalActionDto dto);
    List<PendingApprovalStepResponseDto> getPendingStepsForApprover(AppUser approver);
}
