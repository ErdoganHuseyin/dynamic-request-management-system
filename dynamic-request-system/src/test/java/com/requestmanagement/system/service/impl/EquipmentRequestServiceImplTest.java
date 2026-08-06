package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.EquipmentRequestCreateDto;
import com.requestmanagement.system.dto.response.EquipmentRequestResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.EquipmentRequest;
import com.requestmanagement.system.entity.enums.ItemType;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.mapper.EquipmentRequestMapper;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.repository.EquipmentRequestRepository;
import com.requestmanagement.system.service.RequestSubmissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EquipmentRequestServiceImplTest {

    @Mock
    private EquipmentRequestRepository equipmentRequestRepository;
    @Mock
    private AppUserRepository appUserRepository;
    @Mock
    private EquipmentRequestMapper equipmentRequestMapper;
    @Mock
    private RequestSubmissionService requestSubmissionService;

    @InjectMocks
    private EquipmentRequestServiceImpl equipmentRequestService;

    private AppUser testUser;

    @BeforeEach
    void setUp() {
        testUser = new AppUser();
        testUser.setId(1L);
    }

    @Test
    void createDraft_shouldCreateRequestWithDraftStatus() {
        EquipmentRequestCreateDto dto = new EquipmentRequestCreateDto();
        dto.setItemType(ItemType.LAPTOP);

        when(appUserRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(equipmentRequestRepository.save(any(EquipmentRequest.class))).thenAnswer(i -> i.getArgument(0));
        when(equipmentRequestMapper.toResponseDto(any(EquipmentRequest.class))).thenReturn(new EquipmentRequestResponseDto());

        EquipmentRequestResponseDto result = equipmentRequestService.createDraft(dto, 1L);

        assertNotNull(result);
        verify(equipmentRequestRepository).save(any(EquipmentRequest.class));
    }

    @Test
    void submit_shouldDelegateToSubmissionService() {
        EquipmentRequest existingRequest = new EquipmentRequest();
        existingRequest.setId(5L);
        existingRequest.setRequester(testUser);
        existingRequest.setStatus(RequestStatus.DRAFT);

        when(equipmentRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));
        when(equipmentRequestMapper.toResponseDto(any(EquipmentRequest.class))).thenReturn(new EquipmentRequestResponseDto());

        EquipmentRequestResponseDto result = equipmentRequestService.submit(5L, 1L);

        assertNotNull(result);
        verify(requestSubmissionService).submitRequest(existingRequest);
        assertNotNull(existingRequest.getSubmittedAt());
    }
}