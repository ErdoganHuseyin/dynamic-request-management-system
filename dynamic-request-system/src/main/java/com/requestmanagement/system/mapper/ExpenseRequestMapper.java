package com.requestmanagement.system.mapper;

import com.requestmanagement.system.dto.response.ApprovalStepResponseDto;
import com.requestmanagement.system.dto.response.ExpenseRequestResponseDto;
import com.requestmanagement.system.entity.ExpenseRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class ExpenseRequestMapper {

    public ExpenseRequestResponseDto toResponseDto(ExpenseRequest request){
        List<ApprovalStepResponseDto> steps = request.getApprovalSteps().stream()
                .map(step -> new ApprovalStepResponseDto( step.getSequence(),
                        step.getRequiredRole(),
                        step.getStatus(),
                        step.getAssignedApprover() != null ? step.getAssignedApprover().getFirstName() + " " + step.getAssignedApprover().getLastName() : null,
                        step.getComment(),
                        step.getActedAt())).toList();


        return new ExpenseRequestResponseDto(
                request.getId(),
                request.getCategory(),
                request.getAmount(),
                request.getReceiptDate(),
                request.getInvoiceNumber(),
                request.getDescription(),
                request.getStatus(),
                request.getRequester().getFirstName() + " " + request.getRequester().getLastName(),
                request.getSubmittedAt(),
                steps
        );
    }
}
