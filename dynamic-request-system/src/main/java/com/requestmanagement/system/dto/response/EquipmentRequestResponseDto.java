package com.requestmanagement.system.dto.response;

import com.requestmanagement.system.entity.enums.CostCategory;
import com.requestmanagement.system.entity.enums.ItemType;
import com.requestmanagement.system.entity.enums.RequestStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EquipmentRequestResponseDto {
    private Long id;
    private ItemType itemType;
    private CostCategory costCategory;
    private String reason;
    private RequestStatus status;
    private String requesterFullName;
    private LocalDateTime submittedAt;
    private List<ApprovalStepResponseDto> approvalSteps;
}
