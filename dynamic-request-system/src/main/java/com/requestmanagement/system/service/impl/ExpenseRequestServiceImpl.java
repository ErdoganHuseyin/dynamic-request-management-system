package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.ExpenseRequestCreateDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ApprovalStep;
import com.requestmanagement.system.entity.ExpenseRequest;
import com.requestmanagement.system.entity.enums.ApprovalStepStatus;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.repository.ExpenseRequestRepository;
import com.requestmanagement.system.service.ExpenseRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ExpenseRequestServiceImpl implements ExpenseRequestService {
   private final ExpenseRequestRepository expenseRequestRepository;

    @Override
    public ExpenseRequest createDraft(ExpenseRequestCreateDto dto, AppUser requester) {
        ExpenseRequest request = new ExpenseRequest();
        request.setRequester(requester);
        request.setCategory(dto.getCategory());
        request.setAmount(dto.getAmount());
        request.setReceiptDate(dto.getReceiptDate());
        request.setInvoiceNumber(dto.getInvoiceNumber());
        request.setDescription(dto.getDescription());
        request.setStatus(RequestStatus.DRAFT);

        return expenseRequestRepository.save(request);
    }

    private ApprovalStep buildStep(ExpenseRequest request, RoleName role,int sequence){
        return  ApprovalStep.builder()
                .request(request)
                .sequence(sequence)
                .status(ApprovalStepStatus.PENDING)
                .requiredRole(role)
                .build();
    }

    private void buildApprovalChain(ExpenseRequest request){
        int sequence = 1;
        switch (request.getCategory()){
            case MEAL -> {
                request.getApprovalSteps().add(buildStep(request,RoleName.MANAGER,sequence++));
                if (request.getAmount().compareTo(new BigDecimal("2000")) > 0) {
                    request.getApprovalSteps().add(buildStep(request,RoleName.FINANCE_APPROVER,sequence++));

                }
            }
            case TRAVEL -> {
                request.getApprovalSteps().add(buildStep(request,RoleName.MANAGER,sequence++));
                request.getApprovalSteps().add(buildStep(request,RoleName.FINANCE_APPROVER,sequence++));

            }

            case ACCOMMODATION -> {
                request.getApprovalSteps().add(buildStep(request,RoleName.MANAGER,sequence++));
                request.getApprovalSteps().add(buildStep(request,RoleName.FINANCE_APPROVER,sequence++));
            }

            case EDUCATION -> {
                request.getApprovalSteps().add(buildStep(request,RoleName.MANAGER,sequence++));
                request.getApprovalSteps().add(buildStep(request,RoleName.HR_SPECIALIST,sequence++));
            }
        }

        request.setStatus(RequestStatus.IN_APPROVAL);

    }


    @Override
    @Transactional
    public ExpenseRequest submit(Long requestId) {
        ExpenseRequest request = expenseRequestRepository.findById(requestId)
                .orElseThrow(()-> new IllegalArgumentException("Talep bulunamadı: " + requestId));

        if(request.getStatus() != RequestStatus.DRAFT){
            throw new IllegalStateException("Sadece taslak durumundaki talepler gönderilebilir");
        }

        buildApprovalChain(request);
        request.setSubmittedAt(LocalDateTime.now());

        return expenseRequestRepository.save(request);

    }
}
