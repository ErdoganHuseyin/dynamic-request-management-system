package com.requestmanagement.system.service;

import com.requestmanagement.system.dto.request.EquipmentRequestCreateDto;
import com.requestmanagement.system.dto.response.EquipmentRequestResponseDto;

import java.util.List;

public interface EquipmentRequestService {
    EquipmentRequestResponseDto createDraft(EquipmentRequestCreateDto dto, Long requesterId);
    EquipmentRequestResponseDto submit(Long requestId,Long requesterId);
    EquipmentRequestResponseDto getById(Long id);
    List<EquipmentRequestResponseDto> getMyRequests(Long requesterId);
}
