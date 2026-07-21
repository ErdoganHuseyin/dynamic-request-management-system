package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.EquipmentRequestCreateDto;
import com.requestmanagement.system.dto.response.ApprovalStepResponseDto;
import com.requestmanagement.system.dto.response.EquipmentRequestResponseDto;
import com.requestmanagement.system.entity.*;
import com.requestmanagement.system.entity.enums.*;
import com.requestmanagement.system.repository.EquipmentRequestRepository;
import com.requestmanagement.system.service.EquipmentRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EquipmentRequestServiceImpl implements EquipmentRequestService {
     private final EquipmentRequestRepository equipmentRequestRepository;

    @Override
    public EquipmentRequest createDraft(EquipmentRequestCreateDto dto, AppUser requester) {
        EquipmentRequest request = new EquipmentRequest();
        request.setItemType(dto.getItemType());
        request.setCostCategory(dto.getItemType().costCategory());
        request.setReason(dto.getReason());
        request.setRequester(requester);
        request.setStatus(RequestStatus.DRAFT);
        return equipmentRequestRepository.save(request);
    }

    private ApprovalStep buildStep(Request request, RoleName role,int sequence){
        return ApprovalStep.builder()
                .request(request)
                .sequence(sequence)
                .requiredRole(role)
                .status(ApprovalStepStatus.PENDING)
                .build();
    }

    private void buildApprovalChain(EquipmentRequest request){
     int sequence = 1;

     request.getApprovalSteps().add(buildStep(request,RoleName.MANAGER,sequence++));
     if(request.getCostCategory() == CostCategory.HIGH){
         request.getApprovalSteps().add(buildStep(request,RoleName.IT_ADMIN,sequence++));
     }
    request.setStatus(RequestStatus.IN_APPROVAL);
    }

    @Override
    @Transactional
    public EquipmentRequest submit(Long requestId) {
        EquipmentRequest request = equipmentRequestRepository.findById(requestId)
                        .orElseThrow(()-> new IllegalArgumentException("Talep bulunamadı: " + requestId));
        if(request.getStatus() != RequestStatus.DRAFT){
            throw new IllegalStateException("Sadece taslak durumundaki talepler gönderilebilir");
        }

        buildApprovalChain(request);
        request.setSubmittedAt(LocalDateTime.now());
        return equipmentRequestRepository.save(request);
    }

    private EquipmentRequestResponseDto toResponseDto(EquipmentRequest request){
        List<ApprovalStepResponseDto> steps = request.getApprovalSteps().stream()
                .map(step -> new ApprovalStepResponseDto( step.getSequence(),
                        step.getRequiredRole(),
                        step.getStatus(),
                        step.getAssignedApprover() != null ? step.getAssignedApprover().getFirstName() + " " + step.getAssignedApprover().getLastName() : null,
                        step.getComment(),
                        step.getActedAt())).toList();


        return new EquipmentRequestResponseDto(
                request.getId(),
                request.getItemType(),
                request.getCostCategory(),
                request.getReason(),
                request.getStatus(),
                request.getRequester().getFirstName() + " " + request.getRequester().getLastName(),
                request.getSubmittedAt(),
                steps
        );
    }


    @Override
    public EquipmentRequestResponseDto getById(Long id) {
        EquipmentRequest request = equipmentRequestRepository.findById(id)
                .orElseThrow(()-> new IllegalArgumentException("Talep bulunamadı: " + id));
        return toResponseDto(request);
    }

    @Override
    public List<EquipmentRequestResponseDto> getMyRequests(AppUser requester) {
        return equipmentRequestRepository.findByRequester(requester).stream()
                .map(request -> this.toResponseDto(request)).toList();
    }
}
