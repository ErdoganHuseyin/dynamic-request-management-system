package com.requestmanagement.system.dto.response;

import com.requestmanagement.system.entity.enums.RequestType;
import com.requestmanagement.system.entity.enums.RoleName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PendingApprovalStepResponseDto {
    private Long stepId;
    private Long requestId;
    private RequestType requestType;
    private RoleName requiredRole;
    private Integer sequence;
    private String requesterFullName;
}
