package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.ApprovalActionDto;
import com.requestmanagement.system.dto.response.PendingApprovalStepResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ApprovalStep;
import com.requestmanagement.system.entity.Request;
import com.requestmanagement.system.entity.enums.ApprovalStepStatus;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.repository.ApprovalStepRepository;
import com.requestmanagement.system.service.ApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApprovalServiceImpl implements ApprovalService {
    private final ApprovalStepRepository approvalStepRepository;
    private final AppUserRepository appUserRepository;

    private ApprovalStep getPendingStepAndValidate(Long stepId, AppUser approver) {
        ApprovalStep step = approvalStepRepository.findById(stepId)
                .orElseThrow(() -> new IllegalArgumentException("Onay adımı bulunamadı: " + stepId));
        if (step.getStatus() != ApprovalStepStatus.PENDING) {
            throw new IllegalStateException("Bu adım zaten işleme alınmış");
        }
        if (!approver.hasRole(step.getRequiredRole())) {
            throw new IllegalArgumentException("Bu kullanıcı bu adımı onaylamaya yetkili değil");
        }
        return step;
    }

    @Override
    @Transactional
    public void rejectStep(Long stepId, Long approverId, ApprovalActionDto dto) {
        AppUser approver = appUserRepository.findById(approverId)
                .orElseThrow(()-> new IllegalArgumentException("Kullanıcı bulunamadı: " + approverId));

        if (dto.getComment() == null || dto.getComment().isBlank()) {
            throw new IllegalArgumentException("Red işleminde açıklama zorunludur");
        }
        ApprovalStep step = getPendingStepAndValidate(stepId, approver);
        step.setStatus(ApprovalStepStatus.REJECTED);
        step.setAssignedApprover(approver);
        step.setActedAt(LocalDateTime.now());
        step.setComment(dto.getComment());
        step.getRequest().setStatus(RequestStatus.REJECTED);

    }

    @Override
    @Transactional
    public void approveStep(Long stepId, Long approverId, ApprovalActionDto dto) {
        AppUser approver = appUserRepository.findById(approverId)
                .orElseThrow(()-> new IllegalArgumentException("Kullanıcı bulunamadı: " + approverId));
        ApprovalStep step = getPendingStepAndValidate(stepId, approver);
        step.setStatus(ApprovalStepStatus.APPROVED);
        step.setAssignedApprover(approver);
        step.setActedAt(LocalDateTime.now());
        step.setComment(dto.getComment());

        Request request = step.getRequest();
        boolean allApproved = request.getApprovalSteps().stream()
                .allMatch(s -> s.getStatus() == ApprovalStepStatus.APPROVED);
        if (allApproved) {
            request.setStatus(RequestStatus.APPROVED);
        }


    }

    @Override
    @Transactional(readOnly = true)
    public List<PendingApprovalStepResponseDto> getPendingStepsForApprover(Long approverId) {
        AppUser approver = appUserRepository.findById(approverId)
                .orElseThrow(()-> new IllegalArgumentException("Kullanıcı bulunamadı: " + approverId));

        List<RoleName> approverRoles = approver.getRoles().stream()
                .map(role -> role.getName()).toList();
        List<ApprovalStep> pendingSteps = approvalStepRepository.
                findByRequiredRoleInAndStatus(approverRoles, ApprovalStepStatus.PENDING);
        return pendingSteps.stream().map(step -> new PendingApprovalStepResponseDto(
                step.getId(),
                step.getRequest().getId(),
                step.getRequest().getRequestType(),
                step.getRequiredRole(),
                step.getSequence(),
                step.getRequest().getRequester().getFirstName() + " "
                        + step.getRequest().getRequester().getLastName()

        )).toList();

    }
}
