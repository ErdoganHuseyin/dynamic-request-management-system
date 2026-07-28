package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.LeaveRequestCreateDto;
import com.requestmanagement.system.dto.response.LeaveRequestResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.LeaveRequest;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;


import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class LeaveRequestServiceImplTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;
    @Mock
    private AppUserRepository appUserRepository;
    @Mock
    private LeaveRequestMapper leaveRequestMapper;
    @Mock private ApproverResolver approverResolver;

    @InjectMocks
    private LeaveRequestServiceImpl leaveRequestService;

    private AppUser testUser1;
    private AppUser testUser2;
    @BeforeEach
    void setUp(){
        MockitoAnnotations.openMocks(this);
        testUser1 = new AppUser();
        testUser1.setId(1L);

        testUser2 = new AppUser();
        testUser2.setId(2L);
        lenient().when(approverResolver.resolveApprover(any(), any())).thenReturn(testUser2);

    }

    @Test
    void createDraft_shouldCreateRequestWithDraftStatus() {
        LeaveRequestCreateDto dto = new LeaveRequestCreateDto(
                LeaveType.CASUAL_LEAVE,
                LocalDate.of(2026,1,10),
                LocalDate.of(2026,1,12),
                "Kişisel İşler");

        when(appUserRepository.findById(1L)).thenReturn(Optional.of(testUser1));
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));


        LeaveRequestResponseDto fakeResponse = new LeaveRequestResponseDto();
        when(leaveRequestMapper.toResponseDto(any(LeaveRequest.class))).thenReturn(fakeResponse);
        LeaveRequestResponseDto result = leaveRequestService.createDraft(dto,1L);
        assertNotNull(result);
        verify(leaveRequestRepository, times(1)).save(any(LeaveRequest.class));
        verify(appUserRepository, times(1)).findById(1L);
    }
    @Test
    void submit_shouldSucceed_whenRequestIsValid() {
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setRequester(testUser1);
        existingRequest.setLeaveType(LeaveType.CASUAL_LEAVE);
        existingRequest.setTotalDays(2);

        when(leaveRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));

        LeaveRequestResponseDto fakeResponse = new LeaveRequestResponseDto();
        when(leaveRequestMapper.toResponseDto(any(LeaveRequest.class))).thenReturn(fakeResponse);

        LeaveRequestResponseDto result = leaveRequestService.submit(5L, 1L);

        assertNotNull(result);
        assertEquals(RequestStatus.IN_APPROVAL, existingRequest.getStatus());
        assertNotNull(existingRequest.getSubmittedAt());
        assertEquals(1, existingRequest.getApprovalSteps().size());
    }

    @Test
    void submit_shouldThrowException_whenStatusIsNotDraft() {
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.IN_APPROVAL);
        existingRequest.setRequester(testUser1);

        when(leaveRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));

        assertThrows(InvalidRequestStateException.class, () -> {
            leaveRequestService.submit(5L, 1L);
        });
    }

    @Test
    void submit_shouldThrowException_whenRequestNotFound() {
        when(leaveRequestRepository.findById(5L)).thenReturn(Optional.empty());
        assertThrows(RequestNotFoundException.class, () -> {
            leaveRequestService.submit(5L, 1L);
        });
    }


    @Test
    void submit_shouldThrowException_whenUserIsNotOwner() {
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setRequester(testUser2);

        when(leaveRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));

         assertThrows(UnauthorizedRequestException.class, () -> {
            leaveRequestService.submit(5L, 1L);
        });
    }


    @Test
    void submit_shouldAddHrStep_whenAnnualLeaveExceedsThreeDays() {

        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setRequester(testUser1);
        existingRequest.setLeaveType(LeaveType.ANNUAL_LEAVE);
        existingRequest.setTotalDays(5);

        when(leaveRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));

        LeaveRequestResponseDto fakeResponse = new LeaveRequestResponseDto();
        when(leaveRequestMapper.toResponseDto(any(LeaveRequest.class))).thenReturn(fakeResponse);


        leaveRequestService.submit(5L, 1L);


        assertEquals(2, existingRequest.getApprovalSteps().size());
    }

    @Test
    void submit_shouldAddHrStep_whenAnnualLeaveIsThreeDays() {

        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setRequester(testUser1);
        existingRequest.setLeaveType(LeaveType.ANNUAL_LEAVE);
        existingRequest.setTotalDays(3);

        when(leaveRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));

        LeaveRequestResponseDto fakeResponse = new LeaveRequestResponseDto();
        when(leaveRequestMapper.toResponseDto(any(LeaveRequest.class))).thenReturn(fakeResponse);


        leaveRequestService.submit(5L, 1L);


        assertEquals(1, existingRequest.getApprovalSteps().size());
    }

    @Test
    void submit_shouldOnlyAddHrStep_whenSickLeave() {
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setRequester(testUser1);
        existingRequest.setLeaveType(LeaveType.SICK_LEAVE);
        existingRequest.setTotalDays(2);

        when(leaveRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));
        when(leaveRequestMapper.toResponseDto(any(LeaveRequest.class))).thenReturn(new LeaveRequestResponseDto());

        leaveRequestService.submit(5L, 1L);

        assertEquals(1, existingRequest.getApprovalSteps().size());
        assertEquals(RoleName.HR_SPECIALIST, existingRequest.getApprovalSteps().get(0).getRequiredRole());
    }


    @Test
    void submit_shouldAddTwoSteps_whenMaternityLeave() {
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setRequester(testUser1);
        existingRequest.setLeaveType(LeaveType.MATERNITY_LEAVE);
        existingRequest.setTotalDays(90);

        when(leaveRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));
        when(leaveRequestMapper.toResponseDto(any(LeaveRequest.class))).thenReturn(new LeaveRequestResponseDto());

        leaveRequestService.submit(5L, 1L);

        assertEquals(2, existingRequest.getApprovalSteps().size());
    }

    @Test
    void submit_shouldBeApprovedImmediately_whenAdministrative() {
        LeaveRequest existingRequest = new LeaveRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setRequester(testUser1);
        existingRequest.setLeaveType(LeaveType.ADMINISTRATIVE);

        when(leaveRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));
        when(leaveRequestMapper.toResponseDto(any(LeaveRequest.class))).thenReturn(new LeaveRequestResponseDto());

        leaveRequestService.submit(5L, 1L);

        assertEquals(0, existingRequest.getApprovalSteps().size());
        assertEquals(RequestStatus.APPROVED, existingRequest.getStatus());
    }

    @Test
    void getById_shouldReturnDto_whenRequestExists() {
        LeaveRequest existingRequest = new LeaveRequest();
        when(leaveRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));
        when(leaveRequestMapper.toResponseDto(existingRequest)).thenReturn(new LeaveRequestResponseDto());

        LeaveRequestResponseDto result = leaveRequestService.getById(5L);

        assertNotNull(result);
    }

    @Test
    void getById_shouldThrowException_whenRequestNotFound() {
        when(leaveRequestRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(RequestNotFoundException.class, () -> {
            leaveRequestService.getById(5L);
        });
    }

    @Test
    void getMyRequests_shouldReturnDtoList_whenUserExists() {
        when(appUserRepository.findById(1L)).thenReturn(Optional.of(testUser1));
        when(leaveRequestRepository.findByRequester(testUser1)).thenReturn(List.of(new LeaveRequest()));
        when(leaveRequestMapper.toResponseDto(any())).thenReturn(new LeaveRequestResponseDto());

        List<LeaveRequestResponseDto> result = leaveRequestService.getMyRequests(1L);

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    void getMyRequests_shouldThrowException_whenUserNotFound() {
        when(appUserRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            leaveRequestService.getMyRequests(1L);
        });
    }




}