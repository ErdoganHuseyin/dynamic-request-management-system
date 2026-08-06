package com.requestmanagement.system.policy.impl;

import com.requestmanagement.system.entity.ExpenseRequest;
import com.requestmanagement.system.entity.enums.ExpenseCategory;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.policy.ApprovalStepDefinition;
import com.requestmanagement.system.policy.impl.ExpenseApprovalFlowPolicy;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExpenseApprovalFlowPolicyTest {

    private final ExpenseApprovalFlowPolicy policy = new ExpenseApprovalFlowPolicy(new com.requestmanagement.system.policy.ApprovalProperties());

    @Test
    void resolveSteps_shouldReturnManager_whenMealIsBelowThreshold() {
        ExpenseRequest request = new ExpenseRequest();
        request.setCategory(ExpenseCategory.MEAL);
        request.setAmount(new BigDecimal("1500"));

        List<ApprovalStepDefinition> steps = policy.resolveSteps(request);

        assertEquals(1, steps.size());
        assertEquals(RoleName.MANAGER, steps.get(0).getRole());
    }

    @Test
    void resolveSteps_shouldReturnManagerAndFinance_whenMealIsAboveThreshold() {
        ExpenseRequest request = new ExpenseRequest();
        request.setCategory(ExpenseCategory.MEAL);
        request.setAmount(new BigDecimal("2500"));

        List<ApprovalStepDefinition> steps = policy.resolveSteps(request);

        assertEquals(2, steps.size());
        assertEquals(RoleName.MANAGER, steps.get(0).getRole());
        assertEquals(RoleName.FINANCE_APPROVER, steps.get(1).getRole());
    }

    @Test
    void resolveSteps_shouldReturnManagerAndHR_whenEducation() {
        ExpenseRequest request = new ExpenseRequest();
        request.setCategory(ExpenseCategory.EDUCATION);
        request.setAmount(new BigDecimal("5000"));

        List<ApprovalStepDefinition> steps = policy.resolveSteps(request);

        assertEquals(2, steps.size());
        assertEquals(RoleName.MANAGER, steps.get(0).getRole());
        assertEquals(RoleName.HR_SPECIALIST, steps.get(1).getRole());
    }
}