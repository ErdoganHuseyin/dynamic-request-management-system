package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ApprovalStep;
import com.requestmanagement.system.entity.Request;
import com.requestmanagement.system.entity.enums.ApprovalStepStatus;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.policy.ApprovalFlowPolicy;
import com.requestmanagement.system.policy.ApprovalFlowPolicyResolver;
import com.requestmanagement.system.policy.ApprovalStepDefinition;
import com.requestmanagement.system.service.ApproverResolver;
import com.requestmanagement.system.service.RequestSubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


@Service
@RequiredArgsConstructor
public class RequestSubmissionServiceImpl implements RequestSubmissionService {

    private final ApprovalFlowPolicyResolver approvalFlowPolicyResolver;
    private final ApproverResolver approverResolver;


    @Override
    @Transactional
    public void submitRequest(Request request) {

        @SuppressWarnings("unchecked")
        ApprovalFlowPolicy<Request> policy =
                (ApprovalFlowPolicy<Request>) approvalFlowPolicyResolver.resolve(request);

        List<ApprovalStepDefinition> definitions = policy.resolveSteps(request);


        if (definitions.isEmpty()) {
            request.setStatus(RequestStatus.APPROVED);
            request.setCompletedAt(LocalDateTime.now());
            return;
        }

        List<ApprovalStep> steps = new ArrayList<>();
        for (int i = 0; i < definitions.size(); i++) {
            steps.add(toApprovalStep(request, definitions.get(i), i + 1));
        }


        request.getApprovalSteps().addAll(steps);
        request.setStatus(RequestStatus.IN_APPROVAL);
    }

    private ApprovalStep toApprovalStep(Request request, ApprovalStepDefinition def, int sequence) {
        AppUser approver = approverResolver.resolveApprover(request.getRequester(), def.getRole());
        return ApprovalStep.builder()
                .request(request)
                .sequence(sequence)
                .requiredRole(def.getRole())
                .status(sequence == 1 ? ApprovalStepStatus.PENDING : ApprovalStepStatus.WAITING)
                .assignedApprover(approver)
                .build();
    }
}
