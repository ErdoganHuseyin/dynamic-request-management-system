package com.requestmanagement.system.policy.impl;

import com.requestmanagement.system.entity.EquipmentRequest;
import com.requestmanagement.system.entity.enums.CostCategory;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.policy.ApprovalFlowPolicy;
import com.requestmanagement.system.policy.ApprovalStepDefinition;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
@Component
public class EquipmentApprovalFlowPolicy implements ApprovalFlowPolicy<EquipmentRequest> {

    @Override
    public List<ApprovalStepDefinition> resolveSteps(EquipmentRequest request) {
        List<ApprovalStepDefinition> steps = new ArrayList<>();
        steps.add(new ApprovalStepDefinition(RoleName.MANAGER));
        if(request.getCostCategory() == CostCategory.HIGH){
            steps.add(new ApprovalStepDefinition(RoleName.IT_ADMIN));
        }
        return steps;
    }
}

