package com.requestmanagement.system.policy.impl;

import com.requestmanagement.system.entity.EquipmentRequest;
import com.requestmanagement.system.entity.enums.CostCategory;
import com.requestmanagement.system.entity.enums.ItemType;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.policy.ApprovalStepDefinition;
import com.requestmanagement.system.policy.impl.EquipmentApprovalFlowPolicy;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EquipmentApprovalFlowPolicyTest {

    private final EquipmentApprovalFlowPolicy policy = new EquipmentApprovalFlowPolicy();

    @Test
    void resolveSteps_shouldReturnManagerOnly_whenLowCost() {
        EquipmentRequest request = new EquipmentRequest();
        request.setItemType(ItemType.MOUSE);
        request.setCostCategory(CostCategory.LOW);

        List<ApprovalStepDefinition> steps = policy.resolveSteps(request);

        assertEquals(1, steps.size());
        assertEquals(RoleName.MANAGER, steps.get(0).getRole());
    }

    @Test
    void resolveSteps_shouldReturnManagerAndItAdmin_whenHighCost() {
        EquipmentRequest request = new EquipmentRequest();
        request.setItemType(ItemType.LAPTOP);
        request.setCostCategory(CostCategory.HIGH);

        List<ApprovalStepDefinition> steps = policy.resolveSteps(request);

        assertEquals(2, steps.size());
        assertEquals(RoleName.MANAGER, steps.get(0).getRole());
        assertEquals(RoleName.IT_ADMIN, steps.get(1).getRole());
    }
}