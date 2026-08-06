package com.requestmanagement.system.policy.impl;

import com.requestmanagement.system.entity.LeaveRequest;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.policy.ApprovalFlowPolicy;
import com.requestmanagement.system.policy.ApprovalProperties;
import com.requestmanagement.system.policy.ApprovalStepDefinition;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class LeaveApprovalFlowPolicy implements ApprovalFlowPolicy<LeaveRequest> {

    private final ApprovalProperties properties;

    @Override
    public List<ApprovalStepDefinition> resolveSteps(LeaveRequest request) {
        int threshold = properties.getLeave().getAnnualLeaveHrThresholdDays();
        List<ApprovalStepDefinition> steps = new ArrayList<>();

        switch (request.getLeaveType()) {
            case ANNUAL_LEAVE -> {
                steps.add(new ApprovalStepDefinition(RoleName.MANAGER));
                if (request.getTotalDays() > threshold) {
                    steps.add(new ApprovalStepDefinition(RoleName.HR_SPECIALIST));
                }
            }
            case CASUAL_LEAVE -> steps.add(new ApprovalStepDefinition(RoleName.MANAGER));
            case SICK_LEAVE   -> steps.add(new ApprovalStepDefinition(RoleName.HR_SPECIALIST));
            case MATERNITY_LEAVE -> {
                steps.add(new ApprovalStepDefinition(RoleName.HR_SPECIALIST));
                steps.add(new ApprovalStepDefinition(RoleName.COMPANY_ADMIN));
            }
            case ADMINISTRATIVE -> {
                // İdari izin: submit anında otomatik onay (adım üretilmez)
            }
        }
        return steps;
    }
}
