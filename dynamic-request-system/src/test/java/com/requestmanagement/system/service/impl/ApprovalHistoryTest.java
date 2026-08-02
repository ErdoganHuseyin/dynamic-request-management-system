package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.response.ApprovalStepResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ApprovalStep;
import com.requestmanagement.system.entity.LeaveRequest;
import com.requestmanagement.system.entity.enums.ApprovalStepStatus;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.repository.ApprovalStepRepository;
import com.requestmanagement.system.service.ApprovalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class ApprovalHistoryTest {

    @Mock private ApprovalStepRepository approvalStepRepository;
    @Mock private AppUserRepository appUserRepository;
    @Mock private com.requestmanagement.system.mapper.ApprovalMapper approvalMapper;

    @InjectMocks private ApprovalServiceImpl approvalService;

    private AppUser manager;
    private AppUser hr;
    private AppUser requester;

    @BeforeEach
    void setUp() {
        requester = new AppUser(); requester.setId(1L); requester.setFirstName("Talep"); requester.setLastName("Sahibi");
        manager   = new AppUser(); manager.setId(2L);   manager.setFirstName("Müdür");   manager.setLastName("A");
        hr        = new AppUser(); hr.setId(3L);        hr.setFirstName("İK");        hr.setLastName("B");
    }

    @Test
    void getApprovalHistory_shouldReturnSortedSteps_whenRequestIsApproved() {
        ApprovalStep step1 = step(10L, 1, ApprovalStepStatus.APPROVED, manager, "Tamam", LocalDateTime.now().minusDays(1));
        ApprovalStep step2 = step(11L, 2, ApprovalStepStatus.APPROVED, hr,      "Onay", LocalDateTime.now());

        when(approvalStepRepository.findByRequestIdOrderBySequenceAsc(99L))
                .thenReturn(List.of(step1, step2));

        List<ApprovalStepResponseDto> history = approvalService.getApprovalHistory(99L);

        assertEquals(2, history.size());
        assertEquals(1, history.get(0).getSequence());
        assertEquals(2, history.get(1).getSequence());
        assertEquals(ApprovalStepStatus.APPROVED, history.get(0).getStatus());
        assertEquals(ApprovalStepStatus.APPROVED, history.get(1).getStatus());
        assertEquals("Müdür A", history.get(0).getApproverFullName());
        assertEquals("İK B",     history.get(1).getApproverFullName());
    }

    @Test
    void getApprovalHistory_shouldIncludeRejectedAndSkippedSteps() {
        ApprovalStep approved = step(10L, 1, ApprovalStepStatus.APPROVED, manager, "OK", LocalDateTime.now().minusDays(2));
        ApprovalStep rejected = step(11L, 2, ApprovalStepStatus.REJECTED, hr,      "Yetersiz", LocalDateTime.now().minusDays(1));
        ApprovalStep skipped  = step(12L, 3, ApprovalStepStatus.SKIPPED,  hr,      null,       null);

        when(approvalStepRepository.findByRequestIdOrderBySequenceAsc(99L))
                .thenReturn(List.of(approved, rejected, skipped));

        List<ApprovalStepResponseDto> history = approvalService.getApprovalHistory(99L);

        assertEquals(3, history.size());
        assertEquals(ApprovalStepStatus.APPROVED, history.get(0).getStatus());
        assertEquals(ApprovalStepStatus.REJECTED, history.get(1).getStatus());
        assertEquals(ApprovalStepStatus.SKIPPED,  history.get(2).getStatus());
        assertNull(history.get(2).getComment(),      "Skipped step comment null olmalı");
        assertNull(history.get(2).getActedAt(),      "Skipped step actedAt null olmalı");
    }

    @Test
    void getApprovalHistory_shouldReturnEmptyList_whenNoSteps() {
        when(approvalStepRepository.findByRequestIdOrderBySequenceAsc(99L)).thenReturn(List.of());
        assertTrue(approvalService.getApprovalHistory(99L).isEmpty());
    }

    @Test
    void getApprovalHistory_shouldHandleNullApproverGracefully() {
        ApprovalStep step = step(10L, 1, ApprovalStepStatus.WAITING, null, null, null);
        when(approvalStepRepository.findByRequestIdOrderBySequenceAsc(99L))
                .thenReturn(List.of(step));

        List<ApprovalStepResponseDto> history = approvalService.getApprovalHistory(99L);

        assertEquals(1, history.size());
        assertNull(history.get(0).getApproverFullName(), "Atanmamış adımda approver null olmalı (NPE yok)");
        assertNull(history.get(0).getComment());
        assertNull(history.get(0).getActedAt());
    }

    private ApprovalStep step(Long id, int seq, ApprovalStepStatus status, AppUser approver,
                              String comment, LocalDateTime actedAt) {
        ApprovalStep s = new ApprovalStep();
        s.setId(id);
        s.setSequence(seq);
        s.setStatus(status);
        s.setRequiredRole(com.requestmanagement.system.entity.enums.RoleName.MANAGER);
        s.setAssignedApprover(approver);
        s.setComment(comment);
        s.setActedAt(actedAt);
        LeaveRequest req = new LeaveRequest();
        req.setId(99L);
        req.setRequester(requester);
        req.setStatus(RequestStatus.IN_APPROVAL);
        s.setRequest(req);
        return s;
    }
}
