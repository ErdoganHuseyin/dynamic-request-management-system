package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.LeaveRequestCreateDto;
import com.requestmanagement.system.dto.response.LeaveRequestResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.LeaveRequest;
import com.requestmanagement.system.entity.enums.LeaveType;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.mapper.LeaveRequestMapper;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.repository.LeaveRequestRepository;
import com.requestmanagement.system.service.RequestSubmissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveRequestServiceImplTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;
    @Mock
    private AppUserRepository appUserRepository;
    @Mock
    private LeaveRequestMapper leaveRequestMapper;
    @Mock
    private RequestSubmissionService requestSubmissionService;

    @InjectMocks
    private LeaveRequestServiceImpl leaveRequestService;

    private AppUser testUser;

    @BeforeEach
    void setUp() {
        testUser = new AppUser();
        testUser.setId(1L);
    }

    @Test
    void createDraft_shouldSucceed() {
        LeaveRequestCreateDto dto = new LeaveRequestCreateDto();
        dto.setLeaveType(LeaveType.CASUAL_LEAVE);
        dto.setStartDate(LocalDate.now());
        dto.setEndDate(LocalDate.now().plusDays(2));

        when(appUserRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(leaveRequestRepository.save(any(LeaveRequest.class))).thenAnswer(i -> i.getArgument(0));
        when(leaveRequestMapper.toResponseDto(any(LeaveRequest.class))).thenReturn(new LeaveRequestResponseDto());

        LeaveRequestResponseDto result = leaveRequestService.createDraft(dto, 1L);

        assertNotNull(result);
        verify(leaveRequestRepository).save(any(LeaveRequest.class));
    }

    @Test
    void submit_shouldDelegateToSubmissionService() {
        LeaveRequest request = new LeaveRequest();
        request.setId(5L);
        request.setRequester(testUser);
        request.setStatus(RequestStatus.DRAFT);

        when(leaveRequestRepository.findById(5L)).thenReturn(Optional.of(request));
        when(leaveRequestMapper.toResponseDto(any(LeaveRequest.class))).thenReturn(new LeaveRequestResponseDto());

        LeaveRequestResponseDto result = leaveRequestService.submit(5L, 1L);

        assertNotNull(result);

        verify(requestSubmissionService).submitRequest(request);
        assertNotNull(request.getSubmittedAt());
    }
}