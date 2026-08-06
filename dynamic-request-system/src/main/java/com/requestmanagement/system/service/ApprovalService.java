package com.requestmanagement.system.service;

import com.requestmanagement.system.dto.request.ApprovalActionDto;
import com.requestmanagement.system.dto.request.RejectRequestDto;
import com.requestmanagement.system.dto.response.ApprovalStepResponseDto;
import com.requestmanagement.system.dto.response.PendingApprovalStepResponseDto;

import java.util.List;

public interface ApprovalService {
    void approveStep(Long stepId,Long approverId, ApprovalActionDto dto);
    void rejectStep(Long stepId, Long approverId, RejectRequestDto dto);
    List<PendingApprovalStepResponseDto> getPendingStepsForApprover(Long approverId);
    List<ApprovalStepResponseDto> getApprovalHistory(Long requestId);
}
