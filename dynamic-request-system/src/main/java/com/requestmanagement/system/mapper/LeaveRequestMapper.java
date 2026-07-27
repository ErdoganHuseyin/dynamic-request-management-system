package com.requestmanagement.system.mapper;

import com.requestmanagement.system.dto.response.ApprovalStepResponseDto;
import com.requestmanagement.system.dto.response.LeaveRequestResponseDto;
import com.requestmanagement.system.entity.LeaveRequest;
import org.springframework.stereotype.Component;

import java.util.List;
@Component
public class LeaveRequestMapper {

    public LeaveRequestResponseDto toResponseDto(LeaveRequest request){
        List<ApprovalStepResponseDto> steps = request.getApprovalSteps().stream()
                .map(step -> new ApprovalStepResponseDto( step.getSequence(),
                        step.getRequiredRole(),
                        step.getStatus(),
                        step.getAssignedApprover() != null ? step.getAssignedApprover().getFirstName() + " " + step.getAssignedApprover().getLastName() : null,
                        step.getComment(),
                        step.getActedAt())).toList();


        return new LeaveRequestResponseDto(
                request.getId(),
                request.getLeaveType(),
                request.getStartDate(),
                request.getEndDate(),
                request.getTotalDays(),
                request.getDescription(),
                request.getStatus(),
                request.getRequester().getFirstName() + " " + request.getRequester().getLastName(),
                request.getSubmittedAt(),
                steps
        );
    }
}
