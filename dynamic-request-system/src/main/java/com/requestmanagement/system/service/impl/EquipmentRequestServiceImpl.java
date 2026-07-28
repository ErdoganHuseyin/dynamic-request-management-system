package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.EquipmentRequestCreateDto;
import com.requestmanagement.system.dto.response.EquipmentRequestResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ApprovalStep;
import com.requestmanagement.system.entity.EquipmentRequest;
import com.requestmanagement.system.entity.Request;
import com.requestmanagement.system.entity.enums.ApprovalStepStatus;
import com.requestmanagement.system.entity.enums.CostCategory;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.exception.*;
import com.requestmanagement.system.mapper.EquipmentRequestMapper;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.repository.EquipmentRequestRepository;
import com.requestmanagement.system.service.ApproverResolver;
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
     private final AppUserRepository appUserRepository;
     private final EquipmentRequestMapper equipmentRequestMapper;
     private final ApproverResolver approverResolver;

    @Override
    public EquipmentRequestResponseDto createDraft(EquipmentRequestCreateDto dto, Long requesterId) {
        AppUser requester = appUserRepository.findById(requesterId)
                .orElseThrow(() -> new UserNotFoundException("Kullanıcı bulunamadı: " + requesterId));

        EquipmentRequest request = new EquipmentRequest();
        request.setItemType(dto.getItemType());
        request.setCostCategory(dto.getItemType().costCategory());
        request.setReason(dto.getReason());
        request.setRequester(requester);
        request.setStatus(RequestStatus.DRAFT);
        EquipmentRequest saved = equipmentRequestRepository.save(request);
        return equipmentRequestMapper.toResponseDto(saved);
    }

    private ApprovalStep buildStep(Request request, RoleName role,int sequence){
        AppUser approver = approverResolver.resolveApprover(request.getRequester(),role);
        return ApprovalStep.builder()
                .request(request)
                .sequence(sequence)
                .requiredRole(role)
                .status(sequence == 1 ? ApprovalStepStatus.PENDING : ApprovalStepStatus.WAITING)
                .assignedApprover(approver)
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
    public EquipmentRequestResponseDto submit(Long requestId,Long requesterId) {
        EquipmentRequest request = equipmentRequestRepository.findById(requestId)
                        .orElseThrow(()-> new RequestNotFoundException("Talep bulunamadı: " + requestId));

        if(!request.getRequester().getId().equals(requesterId)){
            throw new UnauthorizedRequestException("Bu talebi submit etme yetkiniz yok");
        }
        if(request.getStatus() != RequestStatus.DRAFT){
            throw new InvalidRequestStateException("Sadece taslak durumundaki talepler gönderilebilir");
        }

        buildApprovalChain(request);
        request.setSubmittedAt(LocalDateTime.now());

        return equipmentRequestMapper.toResponseDto(request);
    }




    @Override
    @Transactional(readOnly = true)
    public EquipmentRequestResponseDto getById(Long id) {
        EquipmentRequest request = equipmentRequestRepository.findById(id)
                .orElseThrow(()-> new RequestNotFoundException("Talep bulunamadı: " + id));
        return equipmentRequestMapper.toResponseDto(request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EquipmentRequestResponseDto> getMyRequests(Long requesterId) {
        AppUser requester = appUserRepository.findById(requesterId)
                .orElseThrow(() -> new UserNotFoundException("Kullanıcı bulunamadı: " + requesterId));

        return equipmentRequestRepository.findByRequester(requester).stream()
                .map(request -> this.equipmentRequestMapper.toResponseDto(request)).toList();
    }
}
