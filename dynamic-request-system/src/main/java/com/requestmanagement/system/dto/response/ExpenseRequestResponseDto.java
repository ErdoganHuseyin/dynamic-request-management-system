package com.requestmanagement.system.dto.response;

import com.requestmanagement.system.entity.enums.ExpenseCategory;
import com.requestmanagement.system.entity.enums.RequestStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExpenseRequestResponseDto {
    private Long id;
    private ExpenseCategory category;
    private BigDecimal amount;
    private LocalDate receiptDate;
    private String invoiceNumber;
    private String description;
    private RequestStatus status;
    private String requesterFullName;
    private LocalDateTime submittedAt;
    private List<ApprovalStepResponseDto> approvalSteps;
}
