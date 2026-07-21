package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.LeaveRequestCreateDto;
import com.requestmanagement.system.dto.response.ApprovalStepResponseDto;
import com.requestmanagement.system.dto.response.LeaveRequestResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ApprovalStep;
import com.requestmanagement.system.entity.LeaveRequest;
import com.requestmanagement.system.entity.Request;
import com.requestmanagement.system.entity.enums.ApprovalStepStatus;
import com.requestmanagement.system.entity.enums.LeaveType;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.repository.LeaveRequestRepository;
import com.requestmanagement.system.service.LeaveRequestService;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveRequestServiceImpl implements LeaveRequestService {

    private final LeaveRequestRepository leaveRequestRepository;

    @Override
    public LeaveRequest createDraft(LeaveRequestCreateDto dto, AppUser requester) {
        if(dto.getLeaveType() == LeaveType.ADMINISTRATIVE && !requester.hasRole(RoleName.MANAGER)
                &&  !requester.hasRole(RoleName.COMPANY_ADMIN)){
            throw new IllegalArgumentException("İdari izni sadece Manager veya Company Admin oluşturabilir");
        }
    LeaveRequest request = new LeaveRequest();
    request.setLeaveType(dto.getLeaveType());
    request.setStartDate(dto.getStartDate());
    request.setEndDate(dto.getEndDate());
    request.setDescription(dto.getDescription());
        long totalDays = ChronoUnit.DAYS.between(dto.getStartDate(), dto.getEndDate()) + 1;
        request.setTotalDays((int) totalDays);
    request.setRequester(requester);
    request.setStatus(RequestStatus.DRAFT);
    return leaveRequestRepository.save(request);
    }

    private ApprovalStep buildStep(Request request,RoleName role,int sequence){
        return ApprovalStep.builder()
                .request(request)
                .requiredRole(role)
                .sequence(sequence)
                .status(ApprovalStepStatus.PENDING)
                .build();
    }
    private void buildApprovalChain(LeaveRequest request){
        int sequence = 1;

        switch (request.getLeaveType()){
            case ANNUAL_LEAVE -> {
                request.getApprovalSteps().add(buildStep(request,RoleName.MANAGER,sequence++));
                if (request.getTotalDays() > 3){
                    request.getApprovalSteps().add(buildStep(request,RoleName.HR_SPECIALIST,sequence++));
                }
            }
            case CASUAL_LEAVE -> {
                request.getApprovalSteps().add(buildStep(request,RoleName.MANAGER,sequence++));
            }
            case SICK_LEAVE -> {
                request.getApprovalSteps().add(buildStep(request,RoleName.HR_SPECIALIST,sequence++));
            }
            case MATERNITY_LEAVE -> {
                request.getApprovalSteps().add(buildStep(request,RoleName.HR_SPECIALIST,sequence++));
                request.getApprovalSteps().add(buildStep(request,RoleName.COMPANY_ADMIN,sequence++));
            }
            case ADMINISTRATIVE -> {
                //Submit edildiği an approved olur
            }
        }

        request.setStatus(request.getApprovalSteps().isEmpty() ? RequestStatus.APPROVED : RequestStatus.IN_APPROVAL);
    }
    @Override
    @Transactional
    public LeaveRequest submit(Long requestId){
LeaveRequest request = leaveRequestRepository.findById(requestId)
            .orElseThrow(()-> new IllegalArgumentException("Talep bulunamadı: " + requestId));
    if (request.getStatus() != RequestStatus.DRAFT){
        throw new IllegalStateException("Sadece taslak durumundaki talepler gönderilebilir");
    }

    buildApprovalChain(request);
    request.setSubmittedAt(LocalDateTime.now());
    return leaveRequestRepository.save(request);
    }


    private LeaveRequestResponseDto toResponseDto(LeaveRequest request){
        List<ApprovalStepResponseDto> steps = request.getApprovalSteps().stream()
                .map(step -> new ApprovalStepResponseDto( step.getSequence(),
                step.getRequiredRole(),
                step.getStatus(),
                step.getAssignedApprover() != null ? step.getAssignedApprover().getFirstName() + " " + step.getAssignedApprover().getLastName() : null,
                step.getComment(),
                step.getActedAt())).toList();


        return new LeaveRequestResponseDto(
                request.getId(),
                request.getLeaveType(),
                request.getStartDate(),
                request.getEndDate(),
                request.getTotalDays(),
                request.getDescription(),
                request.getStatus(),
                request.getRequester().getFirstName() + " " + request.getRequester().getLastName(),
                request.getSubmittedAt(),
                steps
        );
    }


    @Override
    public List<LeaveRequestResponseDto> getMyRequests(AppUser requester) {
   return leaveRequestRepository.findByRequester(requester).stream()
           .map(request -> this.toResponseDto(request)).toList();
    }

    @Override
    public LeaveRequestResponseDto getById(Long id) {
        LeaveRequest request = leaveRequestRepository.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("Talep bulunamadı: " +id));
        return toResponseDto(request);
    }
}
