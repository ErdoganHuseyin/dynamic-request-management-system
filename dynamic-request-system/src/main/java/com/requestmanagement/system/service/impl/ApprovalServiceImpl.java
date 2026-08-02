package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.ApprovalActionDto;
import com.requestmanagement.system.dto.request.RejectRequestDto;
import com.requestmanagement.system.dto.response.ApprovalStepResponseDto;
import com.requestmanagement.system.dto.response.PendingApprovalStepResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ApprovalStep;
import com.requestmanagement.system.entity.Request;
import com.requestmanagement.system.entity.enums.ApprovalStepStatus;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.exception.ApprovalStepNotFoundException;
import com.requestmanagement.system.exception.InvalidApprovalStateException;
import com.requestmanagement.system.exception.UnauthorizedApprovalException;
import com.requestmanagement.system.exception.UserNotFoundException;
import com.requestmanagement.system.mapper.ApprovalMapper;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.repository.ApprovalStepRepository;
import com.requestmanagement.system.service.ApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ApprovalServiceImpl implements ApprovalService {

    private final ApprovalStepRepository approvalStepRepository;
    private final AppUserRepository appUserRepository;
    private final ApprovalMapper approvalMapper;

    private ApprovalStep getPendingStepAndValidate(Long stepId, AppUser approver) {
        ApprovalStep step = approvalStepRepository.findById(stepId)
                .orElseThrow(() -> new ApprovalStepNotFoundException("Onay adımı bulunamadı: " + stepId));

        Request request = step.getRequest();
        if (request.getStatus() != RequestStatus.IN_APPROVAL) {
            throw new InvalidApprovalStateException("Talep onay aşamasında değil");
        }

        if (step.getStatus() != ApprovalStepStatus.PENDING) {
            throw new InvalidApprovalStateException("Bu adım zaten işleme alınmış");
        }

        if (step.getAssignedApprover() == null || !step.getAssignedApprover().getId().equals(approver.getId())) {
            throw new UnauthorizedApprovalException("Bu adım size atanmamış, onaylama yetkiniz yok");
        }

        if (request.getRequester().getId().equals(approver.getId())) {
            throw new UnauthorizedApprovalException("Kullanıcı kendi oluşturduğu talebi onaylayamaz veya reddedemez");
        }

        return step;
    }

    @Override
    @Transactional
    public void rejectStep(Long stepId, Long approverId, RejectRequestDto dto) {
        AppUser approver = appUserRepository.findById(approverId)
                .orElseThrow(() -> new UserNotFoundException("Kullanıcı bulunamadı: " + approverId));

        if (dto == null || dto.getComment() == null || dto.getComment().isBlank()) {
            throw new InvalidApprovalStateException("Red işleminde açıklama zorunludur");
        }

        ApprovalStep step = getPendingStepAndValidate(stepId, approver);
        step.setStatus(ApprovalStepStatus.REJECTED);
        step.setActedAt(LocalDateTime.now());
        step.setComment(dto.getComment());

        Request request = step.getRequest();
        request.setStatus(RequestStatus.REJECTED);


        request.setCompletedAt(LocalDateTime.now());

        request.getApprovalSteps().stream()
                .filter(s -> s.getStatus() == ApprovalStepStatus.WAITING || s.getStatus() == ApprovalStepStatus.PENDING)
                .forEach(s -> s.setStatus(ApprovalStepStatus.SKIPPED));
    }

    @Override
    @Transactional
    public void approveStep(Long stepId, Long approverId, ApprovalActionDto dto) {
        AppUser approver = appUserRepository.findById(approverId)
                .orElseThrow(() -> new UserNotFoundException("Kullanıcı bulunamadı: " + approverId));

        ApprovalStep step = getPendingStepAndValidate(stepId, approver);
        step.setStatus(ApprovalStepStatus.APPROVED);
        step.setActedAt(LocalDateTime.now());
        step.setComment(dto != null ? dto.getComment() : null);

        Request request = step.getRequest();

        List<ApprovalStep> allSteps = request.getApprovalSteps().stream()
                .sorted(Comparator.comparingInt(s -> s.getSequence())).toList();

        ApprovalStep nextStep = allSteps.stream()
                .filter(s -> s.getSequence() > step.getSequence() && s.getStatus() == ApprovalStepStatus.WAITING)
                .findFirst()
                .orElse(null);

        if (nextStep != null) {
            nextStep.setStatus(ApprovalStepStatus.PENDING);
        } else {
            boolean allApproved = request.getApprovalSteps().stream()
                    .allMatch(s -> s.getStatus() == ApprovalStepStatus.APPROVED);

            if (allApproved) {
                request.setStatus(RequestStatus.APPROVED);

                request.setCompletedAt(LocalDateTime.now());
            }
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<PendingApprovalStepResponseDto> getPendingStepsForApprover(Long approverId) {
        AppUser approver = appUserRepository.findById(approverId)
                .orElseThrow(() -> new UserNotFoundException("Kullanıcı bulunamadı: " + approverId));

        List<ApprovalStep> pendingSteps = approvalStepRepository.findByAssignedApproverIdAndStatus(approver.getId(), ApprovalStepStatus.PENDING);

        return pendingSteps.stream()
                .map(step -> approvalMapper.toPendingApprovalStepResponseDto(step)).toList();
    }


    @Override
    @Transactional(readOnly = true)
    public List<ApprovalStepResponseDto> getApprovalHistory(Long requestId) {

        List<ApprovalStep> steps = approvalStepRepository.findByRequestIdOrderBySequenceAsc(requestId);

        return steps.stream().map(step -> new ApprovalStepResponseDto(
                step.getSequence(),
                step.getRequiredRole(),
                step.getStatus(),
                step.getAssignedApprover() != null ? step.getAssignedApprover().getFirstName() + " " + step.getAssignedApprover().getLastName() : null,
                step.getComment(),
                step.getActedAt()
        )).toList();
    }
}