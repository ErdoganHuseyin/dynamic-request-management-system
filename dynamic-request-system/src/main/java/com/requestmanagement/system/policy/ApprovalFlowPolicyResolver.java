package com.requestmanagement.system.policy;

import com.requestmanagement.system.policy.impl.EquipmentApprovalFlowPolicy;
import com.requestmanagement.system.policy.impl.ExpenseApprovalFlowPolicy;
import com.requestmanagement.system.policy.impl.LeaveApprovalFlowPolicy;
import org.springframework.stereotype.Component;

import com.requestmanagement.system.entity.EquipmentRequest;
import com.requestmanagement.system.entity.ExpenseRequest;
import com.requestmanagement.system.entity.LeaveRequest;
import com.requestmanagement.system.entity.Request;

import java.util.Map;

@Component
public class ApprovalFlowPolicyResolver {
    private final Map<Class<? extends Request>, ApprovalFlowPolicy<? extends Request>> registry;
    public ApprovalFlowPolicyResolver(
            LeaveApprovalFlowPolicy leave,
            ExpenseApprovalFlowPolicy expense,
            EquipmentApprovalFlowPolicy equipment) {
        this.registry = Map.of(
                LeaveRequest.class,     leave,
                ExpenseRequest.class,   expense,
                EquipmentRequest.class, equipment
        );
    }
    @SuppressWarnings("unchecked")
    public <T extends Request> ApprovalFlowPolicy<T> resolve(T request) {
        ApprovalFlowPolicy<? extends Request> policy = registry.get(request.getClass());
        if (policy == null) {
            throw new IllegalArgumentException(
                    "Bu request tipi için policy tanımlı değil: " + request.getClass().getSimpleName());
        }
        return (ApprovalFlowPolicy<T>) policy;
    }
}
