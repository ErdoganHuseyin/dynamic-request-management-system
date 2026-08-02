package com.requestmanagement.system.policy;

import com.requestmanagement.system.entity.Request;

import java.util.List;

public interface ApprovalFlowPolicy<T extends Request> {
    List<ApprovalStepDefinition> resolveSteps(T request);
}
