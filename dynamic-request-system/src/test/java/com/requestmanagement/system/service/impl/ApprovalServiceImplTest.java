package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.ApprovalActionDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ApprovalStep;
import com.requestmanagement.system.entity.LeaveRequest;
import com.requestmanagement.system.entity.Role;
import com.requestmanagement.system.entity.enums.ApprovalStepStatus;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.repository.ApprovalStepRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ApprovalServiceImplTest {

    @Mock
    private ApprovalStepRepository approvalStepRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @InjectMocks
    private ApprovalServiceImpl approvalService;

    private AppUser managerUser;
    private AppUser noRoleUser;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        Role managerRole = new Role();
        managerRole.setName(RoleName.MANAGER);

        managerUser = new AppUser();
        managerUser.setId(1L);
        managerUser.setRoles(Set.of(managerRole));

        noRoleUser = new AppUser();
        noRoleUser.setId(2L);
        noRoleUser.setRoles(Set.of());
    }

    @Test
    void approveStep_shouldApproveAndKeepInApproval_whenOtherStepsPending() {
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.IN_APPROVAL);

        ApprovalStep step1 = new ApprovalStep();
        step1.setId(10L);
        step1.setStatus(ApprovalStepStatus.PENDING);
        step1.setRequiredRole(RoleName.MANAGER);
        step1.setRequest(existingRequest);

        ApprovalStep step2 = new ApprovalStep();
        step2.setId(11L);
        step2.setStatus(ApprovalStepStatus.PENDING);
        step2.setRequiredRole(RoleName.HR_SPECIALIST);
        step2.setRequest(existingRequest);

        existingRequest.getApprovalSteps().add(step1);
        existingRequest.getApprovalSteps().add(step2);

        when(appUserRepository.findById(1L)).thenReturn(Optional.of(managerUser));
        when(approvalStepRepository.findById(10L)).thenReturn(Optional.of(step1));

        approvalService.approveStep(10L, 1L, new ApprovalActionDto("Uygun"));

        assertEquals(ApprovalStepStatus.APPROVED, step1.getStatus());
        assertEquals(RequestStatus.IN_APPROVAL, existingRequest.getStatus());
    }

    @Test
    void approveStep_shouldApproveRequest_whenAllStepsApproved() {
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.IN_APPROVAL);

        ApprovalStep step1 = new ApprovalStep();
        step1.setId(10L);
        step1.setStatus(ApprovalStepStatus.PENDING);
        step1.setRequiredRole(RoleName.MANAGER);
        step1.setRequest(existingRequest);

        existingRequest.getApprovalSteps().add(step1);   // TEK adım var

        when(appUserRepository.findById(1L)).thenReturn(Optional.of(managerUser));
        when(approvalStepRepository.findById(10L)).thenReturn(Optional.of(step1));

        approvalService.approveStep(10L, 1L, new ApprovalActionDto("Uygun"));

        assertEquals(ApprovalStepStatus.APPROVED, step1.getStatus());
        assertEquals(RequestStatus.APPROVED, existingRequest.getStatus());   // tüm adımlar bitti, talep APPROVED
    }

    @Test
    void rejectStep_shouldThrowException_whenCommentIsBlank() {
        when(appUserRepository.findById(1L)).thenReturn(Optional.of(managerUser));

        assertThrows(IllegalArgumentException.class, () -> {
            approvalService.rejectStep(10L, 1L, new ApprovalActionDto(""));
        });
    }

    @Test
    void rejectStep_shouldRejectRequest_whenCommentProvided() {
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.IN_APPROVAL);

        ApprovalStep step1 = new ApprovalStep();
        step1.setId(10L);
        step1.setStatus(ApprovalStepStatus.PENDING);
        step1.setRequiredRole(RoleName.MANAGER);
        step1.setRequest(existingRequest);

        existingRequest.getApprovalSteps().add(step1);

        when(appUserRepository.findById(1L)).thenReturn(Optional.of(managerUser));
        when(approvalStepRepository.findById(10L)).thenReturn(Optional.of(step1));

        approvalService.rejectStep(10L, 1L, new ApprovalActionDto("Uygun değil"));

        assertEquals(ApprovalStepStatus.REJECTED, step1.getStatus());
        assertEquals(RequestStatus.REJECTED, existingRequest.getStatus());
    }

    @Test
    void approveStep_shouldThrowException_whenStepNotFound() {
        when(appUserRepository.findById(1L)).thenReturn(Optional.of(managerUser));
        when(approvalStepRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            approvalService.approveStep(10L, 1L, new ApprovalActionDto("Uygun"));
        });
    }

    @Test
    void approveStep_shouldThrowException_whenStepAlreadyProcessed() {
        ApprovalStep step1 = new ApprovalStep();
        step1.setId(10L);
        step1.setStatus(ApprovalStepStatus.APPROVED);   // zaten işlenmiş
        step1.setRequiredRole(RoleName.MANAGER);

        when(appUserRepository.findById(1L)).thenReturn(Optional.of(managerUser));
        when(approvalStepRepository.findById(10L)).thenReturn(Optional.of(step1));

        assertThrows(IllegalStateException.class, () -> {
            approvalService.approveStep(10L, 1L, new ApprovalActionDto("Uygun"));
        });
    }

    @Test
    void approveStep_shouldThrowException_whenUserNotAuthorized() {
        ApprovalStep step1 = new ApprovalStep();
        step1.setId(10L);
        step1.setStatus(ApprovalStepStatus.PENDING);
        step1.setRequiredRole(RoleName.MANAGER);

        when(appUserRepository.findById(2L)).thenReturn(Optional.of(noRoleUser));
        when(approvalStepRepository.findById(10L)).thenReturn(Optional.of(step1));

        assertThrows(IllegalArgumentException.class, () -> {
            approvalService.approveStep(10L, 2L, new ApprovalActionDto("Uygun"));
        });
    }

    @Test
    void getPendingStepsForApprover_shouldReturnList_whenStepsExist() {
        when(appUserRepository.findById(1L)).thenReturn(Optional.of(managerUser));
        when(approvalStepRepository.findByRequiredRoleInAndStatus(any(), eq(ApprovalStepStatus.PENDING)))
                .thenReturn(java.util.List.of());

        var result = approvalService.getPendingStepsForApprover(1L);

        assertNotNull(result);
    }
}