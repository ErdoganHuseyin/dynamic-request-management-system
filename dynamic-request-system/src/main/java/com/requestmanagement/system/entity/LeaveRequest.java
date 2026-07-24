package com.requestmanagement.system.entity;

import com.requestmanagement.system.entity.enums.LeaveType;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "leave_requests")
@DiscriminatorValue("LEAVE")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class LeaveRequest extends Request{

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type",nullable = false,length = 30)
    private LeaveType leaveType;


    @NotNull
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @NotNull
    @Column(name = "end_date",nullable = false)
    private LocalDate endDate;

    @Column(name = "total_days",nullable = false)
    private Integer totalDays;
    @NotBlank
    @Column(nullable = false, length = 1000)
    private String description;
}
