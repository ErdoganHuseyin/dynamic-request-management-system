package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.EquipmentRequestCreateDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ApprovalStep;
import com.requestmanagement.system.entity.EquipmentRequest;
import com.requestmanagement.system.entity.Request;
import com.requestmanagement.system.entity.enums.*;
import com.requestmanagement.system.repository.EquipmentRequestRepository;
import com.requestmanagement.system.service.EquipmentRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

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
}
