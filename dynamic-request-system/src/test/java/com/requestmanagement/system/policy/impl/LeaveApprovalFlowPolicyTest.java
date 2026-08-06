package com.requestmanagement.system.policy.impl;

import com.requestmanagement.system.entity.LeaveRequest;
import com.requestmanagement.system.entity.enums.LeaveType;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.policy.ApprovalStepDefinition;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LeaveApprovalFlowPolicyTest {

    private final LeaveApprovalFlowPolicy policy = new LeaveApprovalFlowPolicy(new com.requestmanagement.system.policy.ApprovalProperties());

    @Test
    void resolveSteps_shouldReturnManagerAndHR_whenAnnualLeaveExceedsThreshold() {
        LeaveRequest request = new LeaveRequest();
        request.setLeaveType(LeaveType.ANNUAL_LEAVE);
        request.setTotalDays(5);

        List<ApprovalStepDefinition> steps = policy.resolveSteps(request);

        assertEquals(2, steps.size());
        assertEquals(RoleName.MANAGER, steps.get(0).getRole());
        assertEquals(RoleName.HR_SPECIALIST, steps.get(1).getRole());
    }

    @Test
    void resolveSteps_shouldReturnEmpty_whenAdministrativeLeave() {
        LeaveRequest request = new LeaveRequest();
        request.setLeaveType(LeaveType.ADMINISTRATIVE);

        List<ApprovalStepDefinition> steps = policy.resolveSteps(request);

        assertEquals(0, steps.size());
    }
}