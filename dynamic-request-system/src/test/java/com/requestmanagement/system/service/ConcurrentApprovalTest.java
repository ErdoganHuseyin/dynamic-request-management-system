package com.requestmanagement.system.service;

import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ApprovalStep;
import com.requestmanagement.system.entity.Company;
import com.requestmanagement.system.entity.Department;
import com.requestmanagement.system.entity.LeaveRequest;
import com.requestmanagement.system.entity.enums.ApprovalStepStatus;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.repository.ApprovalStepRepository;
import com.requestmanagement.system.repository.LeaveRequestRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;


@SpringBootTest
class ConcurrentApprovalTest {

    @Autowired private ApprovalStepRepository approvalStepRepository;
    @Autowired private LeaveRequestRepository leaveRequestRepository;
    @Autowired private AppUserRepository appUserRepository;

    @Test
    void shouldThrowOptimisticLockingFailure_whenConcurrentUpdatesOccur() {

        AppUser requester = newPersistedUser("Talep", "Sahibi", "requester@test.com");
        AppUser approver = newPersistedUser("Müdür", "Yönetici", "manager@test.com");

        LeaveRequest request = new LeaveRequest();
        request.setRequester(requester);
        request.setStatus(RequestStatus.IN_APPROVAL);
        request.setLeaveType(com.requestmanagement.system.entity.enums.LeaveType.CASUAL_LEAVE);
        request.setStartDate(LocalDate.now());
        request.setEndDate(LocalDate.now().plusDays(1));
        request.setTotalDays(1);
        request.setDescription("Test");
        leaveRequestRepository.save(request);

        ApprovalStep step = new ApprovalStep();
        step.setRequest(request);
        step.setSequence(1);
        step.setStatus(ApprovalStepStatus.PENDING);
        step.setRequiredRole(com.requestmanagement.system.entity.enums.RoleName.MANAGER);
        step.setAssignedApprover(approver);
        approvalStepRepository.save(step);


        ApprovalStep copy1 = loadInTx(step.getId());
        ApprovalStep copy2 = loadInTx(step.getId());


        copy1.setStatus(ApprovalStepStatus.APPROVED);
        saveInTx(copy1);


        copy2.setStatus(ApprovalStepStatus.REJECTED);
        assertThrows(OptimisticLockingFailureException.class, () -> saveInTx(copy2));
    }

    @Transactional
    protected AppUser newPersistedUser(String first, String last, String email) {
        AppUser u = new AppUser();
        u.setFirstName(first);
        u.setLastName(last);
        u.setEmail(email);
        u.setPassword("x");
        u.setActive(true);
        return appUserRepository.saveAndFlush(u);
    }

    @Transactional
    protected ApprovalStep loadInTx(Long id) {
        return approvalStepRepository.findById(id).orElseThrow();
    }

    @Transactional
    protected void saveInTx(ApprovalStep step) {
        approvalStepRepository.saveAndFlush(step);
    }
}
