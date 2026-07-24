package com.requestmanagement.system.mapper;

import com.requestmanagement.system.dto.response.ApprovalStepResponseDto;
import com.requestmanagement.system.dto.response.EquipmentRequestResponseDto;
import com.requestmanagement.system.entity.EquipmentRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class EquipmentRequestMapper {

   public EquipmentRequestResponseDto toResponseDto(EquipmentRequest request){
        List<ApprovalStepResponseDto> steps = request.getApprovalSteps().stream()
                .map(step -> new ApprovalStepResponseDto( step.getSequence(),
                        step.getRequiredRole(),
                        step.getStatus(),
                        step.getAssignedApprover() != null ? step.getAssignedApprover().getFirstName() + " " + step.getAssignedApprover().getLastName() : null,
                        step.getComment(),
                        step.getActedAt())).toList();


        return new EquipmentRequestResponseDto(
                request.getId(),
                request.getItemType(),
                request.getCostCategory(),
                request.getReason(),
                request.getStatus(),
                request.getRequester().getFirstName() + " " + request.getRequester().getLastName(),
                request.getSubmittedAt(),
                steps
        );
    }
}
