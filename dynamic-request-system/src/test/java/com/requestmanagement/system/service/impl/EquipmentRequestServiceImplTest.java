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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EquipmentRequestServiceImplTest {

    @Mock private EquipmentRequestRepository equipmentRequestRepository;
    @Mock private AppUserRepository appUserRepository;
    @Mock private EquipmentRequestMapper equipmentRequestMapper;
    @InjectMocks private EquipmentRequestServiceImpl equipmentRequestService;

    private AppUser testUser1;
    private AppUser testUser2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        testUser1 = new AppUser();
        testUser1.setId(1L);

        testUser2 = new AppUser();
        testUser2.setId(2L);
    }

    @Test
    void createDraft_shouldCreateRequestWithDraftStatus(){
        EquipmentRequestCreateDto dto = new EquipmentRequestCreateDto(
                ItemType.CABLE,
                "Kablo zedelendi"
        );


        when(appUserRepository.findById(1L)).thenReturn(Optional.of(testUser1));
        when(equipmentRequestRepository.save(any(EquipmentRequest.class))).thenAnswer
                (invocation -> invocation.getArgument(0) );

        EquipmentRequestResponseDto fakeResponse = new EquipmentRequestResponseDto();
        when(equipmentRequestMapper.toResponseDto(any(EquipmentRequest.class))).thenReturn(fakeResponse);

        EquipmentRequestResponseDto result = equipmentRequestService.createDraft(dto,1L);

        assertNotNull(result);
        verify(equipmentRequestRepository,times(1)).save(any(EquipmentRequest.class));
        verify(appUserRepository,times(1)).findById(1L);

    }


    @Test
    void submit_shouldSucceed_whenRequestIsValid(){
        EquipmentRequest existingRequest = new EquipmentRequest();
        existingRequest.setId(5L);
        existingRequest.setRequester(testUser1);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setItemType(ItemType.LAPTOP);
        existingRequest.setCostCategory(ItemType.LAPTOP.costCategory());

        when(equipmentRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));
        EquipmentRequestResponseDto fakeResult = new EquipmentRequestResponseDto();
        when(equipmentRequestMapper.toResponseDto(any(EquipmentRequest.class))).thenReturn(fakeResult);
        EquipmentRequestResponseDto result = equipmentRequestService.submit(5L,1L);

        assertNotNull(result);
        assertEquals(RequestStatus.IN_APPROVAL,existingRequest.getStatus());
        assertNotNull(existingRequest.getSubmittedAt());
        assertEquals(2,existingRequest.getApprovalSteps().size());

    }

    @Test void submit_shouldThrowException_whenStatusIsNotDraft(){
        EquipmentRequest existingRequest = new EquipmentRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.IN_APPROVAL);
        existingRequest.setRequester(testUser1);
        existingRequest.setItemType(ItemType.CABLE);
        existingRequest.setCostCategory(ItemType.CABLE.costCategory());

        when(equipmentRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));
        assertThrows(IllegalStateException.class,() -> {
            equipmentRequestService.submit(5L,1L);
        });
    }


    @Test
    void submit_shouldThrowException_whenRequestNotFound(){

        when(equipmentRequestRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,() -> {
            equipmentRequestService.submit(5L,1L);
        } );
    }

    @Test
    void submit_shouldThrowException_whenUserIsNotOwner(){
        EquipmentRequest existingRequest = new EquipmentRequest();
        existingRequest.setId(5L);
        existingRequest.setRequester(testUser2);
        existingRequest.setStatus(RequestStatus.DRAFT);

        when(equipmentRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));

        assertThrows(IllegalArgumentException.class,()-> {
            equipmentRequestService.submit(5L,1L);
        });

    }


    @Test
    void submit_shouldOnlyAddManager_whenLowCost() {
        EquipmentRequest existingRequest = new EquipmentRequest();
        existingRequest.setId(5L);
        existingRequest.setRequester(testUser1);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setItemType(ItemType.KEYBOARD);
        existingRequest.setCostCategory(ItemType.KEYBOARD.costCategory());

        when(equipmentRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));

        EquipmentRequestResponseDto fakeResponse = new EquipmentRequestResponseDto();
        when(equipmentRequestMapper.toResponseDto(any(EquipmentRequest.class))).thenReturn(fakeResponse);
        equipmentRequestService.submit(5L,1L);

        assertEquals(1,existingRequest.getApprovalSteps().size());
    }

    @Test
    void submit_shouldAddItAdmin_whenHighCost() {
        EquipmentRequest existingRequest = new EquipmentRequest();
        existingRequest.setId(5L);
        existingRequest.setRequester(testUser1);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setItemType(ItemType.LAPTOP);
        existingRequest.setCostCategory(ItemType.LAPTOP.costCategory());

        when(equipmentRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));

        EquipmentRequestResponseDto fakeResponse = new EquipmentRequestResponseDto();

        when(equipmentRequestMapper.toResponseDto(any(EquipmentRequest.class))).thenReturn(fakeResponse);
        equipmentRequestService.submit(5L,1L);

        assertEquals(2,existingRequest.getApprovalSteps().size());

    }


    @Test
    void getById_shouldReturnDto_whenRequestExists() {
        EquipmentRequest existingRequest = new EquipmentRequest();
        when(equipmentRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));
        when(equipmentRequestMapper.toResponseDto(existingRequest)).thenReturn(new EquipmentRequestResponseDto());

        EquipmentRequestResponseDto result = equipmentRequestService.getById(5L);

        assertNotNull(result);
    }

    @Test
    void getById_shouldThrowException_whenRequestNotFound() {
        when(equipmentRequestRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            equipmentRequestService.getById(5L);
        });
    }

    @Test
    void getMyRequests_shouldReturnDtoList_whenUserExists() {
        when(appUserRepository.findById(1L)).thenReturn(Optional.of(testUser1));
        when(equipmentRequestRepository.findByRequester(testUser1)).thenReturn(java.util.List.of(new EquipmentRequest()));
        when(equipmentRequestMapper.toResponseDto(any())).thenReturn(new EquipmentRequestResponseDto());

        java.util.List<EquipmentRequestResponseDto> result = equipmentRequestService.getMyRequests(1L);

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    void getMyRequests_shouldThrowException_whenUserNotFound() {
        when(appUserRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> {
            equipmentRequestService.getMyRequests(1L);
        });
    }
}