package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.ExpenseRequestCreateDto;
import com.requestmanagement.system.dto.response.ExpenseRequestResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ExpenseRequest;
import com.requestmanagement.system.entity.enums.ExpenseCategory;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.mapper.ExpenseRequestMapper;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.repository.ExpenseRequestRepository;
import com.requestmanagement.system.service.RequestSubmissionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ExpenseRequestServiceImplTest {

    @Mock
    private ExpenseRequestRepository expenseRequestRepository;
    @Mock
    private AppUserRepository appUserRepository;
    @Mock
    private ExpenseRequestMapper expenseRequestMapper;
    @Mock
    private RequestSubmissionService requestSubmissionService;

    @InjectMocks
    private ExpenseRequestServiceImpl expenseRequestService;

    private AppUser testUser;

    @BeforeEach
    void setUp() {
        testUser = new AppUser();
        testUser.setId(1L);
    }

    @Test
    void createDraft_shouldCreateRequestWithDraftStatus() {
        ExpenseRequestCreateDto dto = new ExpenseRequestCreateDto();
        dto.setCategory(ExpenseCategory.TRAVEL);
        dto.setAmount(new BigDecimal("1500"));

        when(appUserRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(expenseRequestRepository.save(any(ExpenseRequest.class))).thenAnswer(i -> i.getArgument(0));
        when(expenseRequestMapper.toResponseDto(any(ExpenseRequest.class))).thenReturn(new ExpenseRequestResponseDto());

        ExpenseRequestResponseDto result = expenseRequestService.createDraft(dto, 1L);

        assertNotNull(result);
        verify(expenseRequestRepository).save(any(ExpenseRequest.class));
    }

    @Test
    void submit_shouldCallSubmissionService() {
        ExpenseRequest existingRequest = new ExpenseRequest();
        existingRequest.setId(5L);
        existingRequest.setRequester(testUser);
        existingRequest.setStatus(RequestStatus.DRAFT);

        when(expenseRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));
        when(expenseRequestMapper.toResponseDto(any(ExpenseRequest.class))).thenReturn(new ExpenseRequestResponseDto());

        ExpenseRequestResponseDto result = expenseRequestService.submit(5L, 1L);

        assertNotNull(result);
        verify(requestSubmissionService).submitRequest(existingRequest);
        assertNotNull(existingRequest.getSubmittedAt());
    }
}