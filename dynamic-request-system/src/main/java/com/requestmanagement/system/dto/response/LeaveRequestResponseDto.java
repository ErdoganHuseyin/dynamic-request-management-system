package com.requestmanagement.system.dto.response;

import com.requestmanagement.system.entity.enums.LeaveType;
import com.requestmanagement.system.entity.enums.RequestStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LeaveRequestResponseDto {
    private Long id;
    private LeaveType leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer totalDays;
    private String description;
    private RequestStatus status;
    private String requesterFullName;
    private LocalDateTime submittedAt;
    private List<ApprovalStepResponseDto> approvalSteps;
}
