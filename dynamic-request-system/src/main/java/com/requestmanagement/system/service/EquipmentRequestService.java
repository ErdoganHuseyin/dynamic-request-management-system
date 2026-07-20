package com.requestmanagement.system.service;

import com.requestmanagement.system.dto.request.EquipmentRequestCreateDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.EquipmentRequest;

public interface EquipmentRequestService {
    EquipmentRequest createDraft(EquipmentRequestCreateDto dto, AppUser requester);
    EquipmentRequest submit(Long requestId);
}
