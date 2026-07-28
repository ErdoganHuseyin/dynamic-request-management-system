package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.LeaveRequestCreateDto;
import com.requestmanagement.system.dto.response.LeaveRequestResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ApprovalStep;
import com.requestmanagement.system.entity.LeaveRequest;
import com.requestmanagement.system.entity.Request;
import com.requestmanagement.system.entity.enums.ApprovalStepStatus;
import com.requestmanagement.system.entity.enums.LeaveType;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.exception.InvalidRequestStateException;
import com.requestmanagement.system.exception.RequestNotFoundException;
import com.requestmanagement.system.exception.UnauthorizedRequestException;
import com.requestmanagement.system.exception.UserNotFoundException;
import com.requestmanagement.system.mapper.LeaveRequestMapper;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.repository.LeaveRequestRepository;
import com.requestmanagement.system.service.ApproverResolver;
import com.requestmanagement.system.service.LeaveRequestService;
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
    private final AppUserRepository appUserRepository;
    private final LeaveRequestMapper leaveRequestMapper;
    private final ApproverResolver approverResolver;

    @Override
    public LeaveRequestResponseDto createDraft(LeaveRequestCreateDto dto, Long requesterId) {
        AppUser requester = appUserRepository.findById(requesterId)
                .orElseThrow(() -> new UserNotFoundException("Kullanıcı bulunamadı: " + requesterId));

        if(dto.getLeaveType() == LeaveType.ADMINISTRATIVE && !requester.hasRole(RoleName.MANAGER)
                &&  !requester.hasRole(RoleName.COMPANY_ADMIN)){
            throw new UnauthorizedRequestException("İdari izni sadece Manager veya Company Admin oluşturabilir");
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
    LeaveRequest saved = leaveRequestRepository.save(request);
    return leaveRequestMapper.toResponseDto(saved);
    }

    private ApprovalStep buildStep(Request request,RoleName role,int sequence){
        AppUser approver = approverResolver.resolveApprover(request.getRequester(),role);
        return ApprovalStep.builder()
                .request(request)
                .requiredRole(role)
                .sequence(sequence)
                .status(sequence == 1 ? ApprovalStepStatus.PENDING : ApprovalStepStatus.WAITING)
                .assignedApprover(approver)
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
    public LeaveRequestResponseDto submit(Long requestId,Long requesterId){
LeaveRequest request = leaveRequestRepository.findById(requestId)
            .orElseThrow(()-> new RequestNotFoundException("Talep bulunamadı: " + requestId));

if(!request.getRequester().getId().equals(requesterId)){
    throw new UnauthorizedRequestException("Bu talebi submit etme yetkiniz yok");
}
    if (request.getStatus() != RequestStatus.DRAFT){
        throw new InvalidRequestStateException("Sadece taslak durumundaki talepler gönderilebilir");
    }

    buildApprovalChain(request);
    request.setSubmittedAt(LocalDateTime.now());
    return  leaveRequestMapper.toResponseDto(request);
    }





    @Override
    @Transactional(readOnly = true)
    public List<LeaveRequestResponseDto> getMyRequests(Long requesterId) {
        AppUser requester = appUserRepository.findById(requesterId)
                .orElseThrow(() -> new UserNotFoundException("Kullanıcı bulunamadı: " + requesterId));

        return leaveRequestRepository.findByRequester(requester).stream()
           .map(request -> this.leaveRequestMapper.toResponseDto(request)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveRequestResponseDto getById(Long id) {
        LeaveRequest request = leaveRequestRepository.findById(id)
                .orElseThrow(()-> new RequestNotFoundException("Talep bulunamadı: " +id));
        return leaveRequestMapper.toResponseDto(request);
    }
}
