package com.requestmanagement.system.mapper;

import com.requestmanagement.system.dto.response.PendingApprovalStepResponseDto;
import com.requestmanagement.system.entity.ApprovalStep;
import org.springframework.stereotype.Component;

@Component
public class ApprovalMapper {
    public PendingApprovalStepResponseDto toPendingApprovalStepResponseDto(ApprovalStep step){
        return new PendingApprovalStepResponseDto(
                step.getId(),
                step.getRequest().getId(),
                step.getRequest().getRequestType(),
                step.getRequiredRole(),
                step.getSequence(),
                step.getRequest().getRequester().getFirstName()
                        + " " + step.getRequest().getRequester().getLastName()
        );
    }
}
