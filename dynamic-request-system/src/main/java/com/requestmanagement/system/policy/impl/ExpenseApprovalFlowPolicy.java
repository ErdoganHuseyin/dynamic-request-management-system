package com.requestmanagement.system.policy.impl;

import com.requestmanagement.system.entity.ExpenseRequest;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.policy.ApprovalFlowPolicy;
import com.requestmanagement.system.policy.ApprovalProperties;
import com.requestmanagement.system.policy.ApprovalStepDefinition;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ExpenseApprovalFlowPolicy implements ApprovalFlowPolicy<ExpenseRequest> {

    private final ApprovalProperties properties;

    @Override
    public List<ApprovalStepDefinition> resolveSteps(ExpenseRequest request) {
        BigDecimal mealThreshold = properties.getExpense().getMealFinanceThreshold();
        List<ApprovalStepDefinition> steps = new ArrayList<>();

        switch (request.getCategory()) {
            case MEAL -> {
                steps.add(new ApprovalStepDefinition(RoleName.MANAGER));
                if (request.getAmount().compareTo(mealThreshold) > 0) {
                    steps.add(new ApprovalStepDefinition(RoleName.FINANCE_APPROVER));
                }
            }
            case TRAVEL, ACCOMMODATION -> {
                steps.add(new ApprovalStepDefinition(RoleName.MANAGER));
                steps.add(new ApprovalStepDefinition(RoleName.FINANCE_APPROVER));
            }
            case EDUCATION -> {
                steps.add(new ApprovalStepDefinition(RoleName.MANAGER));
                steps.add(new ApprovalStepDefinition(RoleName.HR_SPECIALIST));
            }
        }
        return steps;
    }
}
