package com.requestmanagement.system.dto.response;

import com.requestmanagement.system.entity.enums.ApprovalStepStatus;
import com.requestmanagement.system.entity.enums.RoleName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApprovalStepResponseDto {
    private Integer sequence;
    private RoleName requiredRole;
    private ApprovalStepStatus status;
    private String approverFullName;
    private String comment;
    private LocalDateTime actedAt;
}
