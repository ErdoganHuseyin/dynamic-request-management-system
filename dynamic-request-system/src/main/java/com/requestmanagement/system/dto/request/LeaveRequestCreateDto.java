package com.requestmanagement.system.dto.request;

import com.requestmanagement.system.entity.enums.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LeaveRequestCreateDto {
    private LeaveType leaveType;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
}
