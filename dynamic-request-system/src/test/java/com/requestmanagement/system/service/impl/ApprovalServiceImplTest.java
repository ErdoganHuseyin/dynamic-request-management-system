package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.ApprovalActionDto;
import com.requestmanagement.system.dto.request.RejectRequestDto;
import com.requestmanagement.system.dto.response.PendingApprovalStepResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ApprovalStep;
import com.requestmanagement.system.entity.LeaveRequest;
import com.requestmanagement.system.entity.Role;
import com.requestmanagement.system.entity.enums.ApprovalStepStatus;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.exception.ApprovalStepNotFoundException;
import com.requestmanagement.system.exception.InvalidApprovalStateException;
import com.requestmanagement.system.exception.UnauthorizedApprovalException;
import com.requestmanagement.system.mapper.ApprovalMapper;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.repository.ApprovalStepRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
@ExtendWith(MockitoExtension.class)
class ApprovalServiceImplTest {

    @Mock
    private ApprovalStepRepository approvalStepRepository;

    @Mock
    private AppUserRepository appUserRepository;

    @Mock
    ApprovalMapper approvalMapper;

    @InjectMocks
    private ApprovalServiceImpl approvalService;

    private AppUser requesterUser;
    private AppUser approverUser;
    private AppUser otherUser;

    @BeforeEach
    void setUp() {
        Role managerRole = new Role();
        managerRole.setName(RoleName.MANAGER);

        requesterUser = new AppUser();
        requesterUser.setId(1L);
        requesterUser.setFirstName("Ahmet");
        requesterUser.setLastName("Yılmaz");

        approverUser = new AppUser();
        approverUser.setId(2L);
        approverUser.setFirstName("Mehmet");
        approverUser.setLastName("Kaya");

        otherUser = new AppUser();
        otherUser.setId(3L);
        otherUser.setFirstName("Ayşe");
        otherUser.setLastName("Demir");

    }

    @Test
    void approveStep_shouldApproveCurrentStepAndSetNextStepToPending_whenMoreStepsExist() {
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.IN_APPROVAL);
        existingRequest.setRequester(requesterUser);

        ApprovalStep step1 = new ApprovalStep();
        step1.setId(10L);
        step1.setSequence(1);
        step1.setStatus(ApprovalStepStatus.PENDING);
        step1.setAssignedApprover(approverUser);
        step1.setRequest(existingRequest);

        ApprovalStep step2 = new ApprovalStep();
        step2.setId(11L);
        step2.setSequence(2);
        step2.setStatus(ApprovalStepStatus.WAITING);
        step2.setAssignedApprover(otherUser);
        step2.setRequest(existingRequest);

        existingRequest.getApprovalSteps().add(step1);
        existingRequest.getApprovalSteps().add(step2);

        when(appUserRepository.findById(2L)).thenReturn(Optional.of(approverUser));
        when(approvalStepRepository.findById(10L)).thenReturn(Optional.of(step1));

        approvalService.approveStep(10L, 2L, new ApprovalActionDto("Uygun"));

        assertEquals(ApprovalStepStatus.APPROVED, step1.getStatus());
        assertEquals(ApprovalStepStatus.PENDING,step2.getStatus());
        assertEquals(RequestStatus.IN_APPROVAL, existingRequest.getStatus());
    }

    @Test
    void approveStep_shouldApproveRequest_whenAllStepsApproved() {
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.IN_APPROVAL);
        existingRequest.setRequester(requesterUser);

        ApprovalStep step1 = new ApprovalStep();
        step1.setId(10L);
        step1.setSequence(1);
        step1.setStatus(ApprovalStepStatus.PENDING);
        step1.setAssignedApprover(approverUser);
        step1.setRequest(existingRequest);

        existingRequest.getApprovalSteps().add(step1);

        when(appUserRepository.findById(2L)).thenReturn(Optional.of(approverUser));
        when(approvalStepRepository.findById(10L)).thenReturn(Optional.of(step1));

        approvalService.approveStep(10L, 2L, new ApprovalActionDto("Uygun"));

        assertEquals(ApprovalStepStatus.APPROVED, step1.getStatus());
        assertEquals(RequestStatus.APPROVED, existingRequest.getStatus());
    }

    @Test

    void rejectStep_shouldThrowInvalidApprovalStateException_whenCommentIsBlank() {
        when(appUserRepository.findById(2L)).thenReturn(Optional.of(approverUser));

        assertThrows(InvalidApprovalStateException.class, () -> {
            approvalService.rejectStep(10L, 2L, new RejectRequestDto(" "));
        });
    }

    @Test
    void rejectStep_shouldRejectRequestAndSetRemainingStepsToSkipped() {
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.IN_APPROVAL);
        existingRequest.setRequester(requesterUser);

        ApprovalStep step1 = new ApprovalStep();
        step1.setId(10L);
        step1.setSequence(1);
        step1.setStatus(ApprovalStepStatus.PENDING);
        step1.setAssignedApprover(approverUser);
        step1.setRequest(existingRequest);

        ApprovalStep step2 = new ApprovalStep();
        step2.setId(11L);
        step2.setSequence(2);
        step2.setStatus(ApprovalStepStatus.WAITING);
        step2.setAssignedApprover(otherUser);
        step2.setRequest(existingRequest);

        existingRequest.getApprovalSteps().add(step1);
        existingRequest.getApprovalSteps().add(step2);

        when(appUserRepository.findById(2L)).thenReturn(Optional.of(approverUser));
        when(approvalStepRepository.findById(10L)).thenReturn(Optional.of(step1));

        approvalService.rejectStep(10L, 2L, new RejectRequestDto("Uygun değil"));

        assertEquals(ApprovalStepStatus.REJECTED, step1.getStatus());
        assertEquals(ApprovalStepStatus.SKIPPED,step2.getStatus());
        assertEquals(RequestStatus.REJECTED, existingRequest.getStatus());
    }

    @Test
    void approveStep_shouldThrowApprovalStepNotFoundException_whenStepNotFound() {
        when(appUserRepository.findById(2L)).thenReturn(Optional.of(approverUser));
        when(approvalStepRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(ApprovalStepNotFoundException.class, () -> {
            approvalService.approveStep(10L, 2L, new ApprovalActionDto("Uygun"));
        });
    }

    @Test
    void approveStep_shouldThrowInvalidApprovalStateException_whenStepNotPending() {
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setStatus(RequestStatus.IN_APPROVAL);
        existingRequest.setRequester(requesterUser);

        ApprovalStep step1 = new ApprovalStep();
        step1.setId(10L);
        step1.setStatus(ApprovalStepStatus.APPROVED);
        step1.setAssignedApprover(approverUser);
        step1.setRequest(existingRequest);

        when(appUserRepository.findById(2L)).thenReturn(Optional.of(approverUser));
        when(approvalStepRepository.findById(10L)).thenReturn(Optional.of(step1));

        assertThrows(InvalidApprovalStateException.class, () -> {
            approvalService.approveStep(10L, 2L, new ApprovalActionDto("Uygun"));
        });
    }

    @Test
    void approveStep_shouldThrowUnauthorizedException_whenUserIsNotAssignedApprover() {
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.IN_APPROVAL);
        existingRequest.setRequester(requesterUser);

        ApprovalStep step1 = new ApprovalStep();
        step1.setId(10L);
        step1.setStatus(ApprovalStepStatus.PENDING);
        step1.setAssignedApprover(approverUser);
        step1.setRequest(existingRequest);

        when(appUserRepository.findById(3L)).thenReturn(Optional.of(otherUser));
        when(approvalStepRepository.findById(10L)).thenReturn(Optional.of(step1));

        assertThrows(UnauthorizedApprovalException.class, () -> {
            approvalService.approveStep(10L, 3L, new ApprovalActionDto("Uygun"));
        });
    }

    @Test
    void getPendingStepsForApprover_shouldReturnMappedDtoList() {
        ApprovalStep pendingStep = new ApprovalStep();
        pendingStep.setId(10L);
        pendingStep.setStatus(ApprovalStepStatus.PENDING);
        pendingStep.setAssignedApprover(approverUser);

        PendingApprovalStepResponseDto dto = new PendingApprovalStepResponseDto(10L,5L,null,RoleName.MANAGER,1,"Ahmet Yılmaz");

        when(appUserRepository.findById(2L)).thenReturn(Optional.of(approverUser));
        when(approvalStepRepository.findByAssignedApproverIdAndStatus(2L,ApprovalStepStatus.PENDING))
                .thenReturn(List.of(pendingStep));
        when(approvalMapper.toPendingApprovalStepResponseDto(pendingStep)).thenReturn(dto);

        List<PendingApprovalStepResponseDto> result = approvalService.getPendingStepsForApprover(2L);


        assertNotNull(result);
        assertEquals(1,result.size());
        verify(approvalStepRepository).findByAssignedApproverIdAndStatus(2L,ApprovalStepStatus.PENDING);
    }


    @Test
    void approveStep_shouldThrowUnauthorizedException_whenRequesterTriesToApproveOwnRequest(){
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.IN_APPROVAL);
        existingRequest.setRequester(requesterUser);

        ApprovalStep step1 = new ApprovalStep();
        step1.setId(10L);
        step1.setStatus(ApprovalStepStatus.PENDING);
        step1.setAssignedApprover(requesterUser);
        step1.setRequest(existingRequest);

        when(appUserRepository.findById(1L)).thenReturn(Optional.of(requesterUser));
        when(approvalStepRepository.findById(10L)).thenReturn(Optional.of(step1));

        assertThrows(UnauthorizedApprovalException.class,()->{
            approvalService.approveStep(10L,1L,new ApprovalActionDto("Kendi Talebi"));
        });

    }
}