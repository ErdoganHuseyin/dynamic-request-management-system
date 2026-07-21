package com.requestmanagement.system.service;

import com.requestmanagement.system.dto.request.EquipmentRequestCreateDto;
import com.requestmanagement.system.dto.response.EquipmentRequestResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.EquipmentRequest;

import java.util.List;

public interface EquipmentRequestService {
    EquipmentRequest createDraft(EquipmentRequestCreateDto dto, AppUser requester);
    EquipmentRequest submit(Long requestId);
    EquipmentRequestResponseDto getById(Long id);
    List<EquipmentRequestResponseDto> getMyRequests(AppUser requester);
}
