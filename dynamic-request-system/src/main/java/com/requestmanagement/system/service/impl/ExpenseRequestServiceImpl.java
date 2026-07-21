package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.ExpenseRequestCreateDto;
import com.requestmanagement.system.dto.response.ApprovalStepResponseDto;
import com.requestmanagement.system.dto.response.ExpenseRequestResponseDto;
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
import java.util.List;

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


    private ExpenseRequestResponseDto toResponseDto(ExpenseRequest request){
        List<ApprovalStepResponseDto> steps = request.getApprovalSteps().stream()
                .map(step -> new ApprovalStepResponseDto( step.getSequence(),
                        step.getRequiredRole(),
                        step.getStatus(),
                        step.getAssignedApprover() != null ? step.getAssignedApprover().getFirstName() + " " + step.getAssignedApprover().getLastName() : null,
                        step.getComment(),
                        step.getActedAt())).toList();


        return new ExpenseRequestResponseDto(
                request.getId(),
                request.getCategory(),
                request.getAmount(),
                request.getReceiptDate(),
                request.getInvoiceNumber(),
                request.getDescription(),
                request.getStatus(),
                request.getRequester().getFirstName() + " " + request.getRequester().getLastName(),
                request.getSubmittedAt(),
                steps
        );
    }

    @Override
    public ExpenseRequestResponseDto getById(Long id) {
        ExpenseRequest request = expenseRequestRepository.findById(id).
                orElseThrow(() -> new IllegalArgumentException("Talep bulunamadı: " + id));
        return  toResponseDto(request);
    }

    @Override
    public List<ExpenseRequestResponseDto> getMyRequests(AppUser requester) {
        return expenseRequestRepository.findByRequester(requester).stream()
                .map(request ->this.toResponseDto(request)).toList();
    }
}
