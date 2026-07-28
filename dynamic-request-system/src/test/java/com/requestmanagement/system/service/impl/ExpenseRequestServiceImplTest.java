package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.ExpenseRequestCreateDto;
import com.requestmanagement.system.dto.response.ExpenseRequestResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ExpenseRequest;
import com.requestmanagement.system.entity.enums.ExpenseCategory;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.exception.InvalidRequestStateException;
import com.requestmanagement.system.exception.RequestNotFoundException;
import com.requestmanagement.system.exception.UnauthorizedRequestException;
import com.requestmanagement.system.exception.UserNotFoundException;
import com.requestmanagement.system.mapper.ExpenseRequestMapper;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.repository.ExpenseRequestRepository;
import com.requestmanagement.system.service.ApproverResolver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ExpenseRequestServiceImplTest {

    @Mock private ExpenseRequestRepository expenseRequestRepository;
    @Mock private AppUserRepository appUserRepository;
    @Mock private ExpenseRequestMapper expenseRequestMapper;
    @Mock private ApproverResolver approverResolver;
    @InjectMocks private ExpenseRequestServiceImpl expenseRequestService;

    private AppUser testUser1;
    private AppUser testUser2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        testUser1 = new AppUser();
        testUser1.setId(1L);

        testUser2 = new AppUser();
        testUser2.setId(2L);
        lenient().when(approverResolver.resolveApprover(any(), any())).thenReturn(testUser2);
    }

    @Test
    void createDraft_shouldCreateRequestWithDraftStatus(){
        ExpenseRequestCreateDto dto = new ExpenseRequestCreateDto(
                ExpenseCategory.MEAL,
                new BigDecimal(1222),
                LocalDate.of(2026,2,3),
                "",
                "Müşteri Yemeği"
        );

        when(appUserRepository.findById(1L)).thenReturn(Optional.of(testUser1));
        when(expenseRequestRepository.save(any(ExpenseRequest.class))).thenAnswer
                (invocation -> invocation.getArgument(0) );

        ExpenseRequestResponseDto fakeResponse = new ExpenseRequestResponseDto();
        when(expenseRequestMapper.toResponseDto(any(ExpenseRequest.class))).thenReturn(fakeResponse);

        ExpenseRequestResponseDto result = expenseRequestService.createDraft(dto,1L);
        assertNotNull(result);
        verify(expenseRequestRepository,times(1)).save(any(ExpenseRequest.class));
        verify(appUserRepository,times(1)).findById(1L);
    }

@Test
void submit_shouldSucceed_whenRequestIsValid(){
        ExpenseRequest existingRequest = new ExpenseRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setRequester(testUser1);
        existingRequest.setCategory(ExpenseCategory.EDUCATION);
        existingRequest.setAmount(new BigDecimal(100));
        existingRequest.setReceiptDate(LocalDate.of(2026,5,1));

        when(expenseRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));
        ExpenseRequestResponseDto fakeResponse = new ExpenseRequestResponseDto();
        when(expenseRequestMapper.toResponseDto(any(ExpenseRequest.class))).thenReturn(fakeResponse);
        ExpenseRequestResponseDto result = expenseRequestService.submit(5L,1L);

        assertNotNull(result);
        assertEquals(RequestStatus.IN_APPROVAL,existingRequest.getStatus());
        assertNotNull(existingRequest.getSubmittedAt());
        assertEquals(2,existingRequest.getApprovalSteps().size());

    }

    @Test
    void submit_shouldThrowException_whenStatusIsNotDraft(){
        ExpenseRequest existingRequest = new ExpenseRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.IN_APPROVAL);
        existingRequest.setRequester(testUser1);
        existingRequest.setCategory(ExpenseCategory.MEAL);
        existingRequest.setAmount(new BigDecimal(1000));
        when(expenseRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));

        assertThrows(InvalidRequestStateException.class,() ->{
            expenseRequestService.submit(5L,1L);
        });
    }

    @Test
    void submit_shouldThrowException_whenRequestNotFound(){
        when(expenseRequestRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(RequestNotFoundException.class,()->{
            expenseRequestService.submit(5L,1L);
        });
    }

    @Test
    void submit_shouldThrowException_whenUserIsNotOwner(){
ExpenseRequest existingRequest = new ExpenseRequest();
existingRequest.setId(5L);
existingRequest.setRequester(testUser2);
existingRequest.setStatus(RequestStatus.DRAFT);

when(expenseRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));

assertThrows(UnauthorizedRequestException.class,()-> {
    expenseRequestService.submit(5L,1L);
});

    }


    @Test
    void submit_shouldOnlyAddManager_whenMealBelowThreshold() {
        ExpenseRequest existingRequest = new ExpenseRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setRequester(testUser1);
        existingRequest.setCategory(ExpenseCategory.MEAL);
        existingRequest.setAmount(new BigDecimal(1000));

        when(expenseRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));

        ExpenseRequestResponseDto fakeResponse = new ExpenseRequestResponseDto();
        when(expenseRequestMapper.toResponseDto(any(ExpenseRequest.class))).thenReturn(fakeResponse);

        expenseRequestService.submit(5L,1L);

        assertEquals(1,existingRequest.getApprovalSteps().size());

    }

    @Test
    void submit_shouldAddFinance_whenMealAboveThreshold() {
        ExpenseRequest existingRequest = new ExpenseRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setRequester(testUser1);
        existingRequest.setCategory(ExpenseCategory.MEAL);
        existingRequest.setAmount(new BigDecimal(3000));

        when(expenseRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));

        ExpenseRequestResponseDto fakeResponse = new ExpenseRequestResponseDto();
        when(expenseRequestMapper.toResponseDto(any(ExpenseRequest.class))).thenReturn(fakeResponse);
        expenseRequestService.submit(5L,1L);

        assertEquals(2,existingRequest.getApprovalSteps().size());


    }

    @Test
    void submit_shouldAlwaysAddFinance_whenTravel() {

        ExpenseRequest existingRequest = new ExpenseRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setRequester(testUser1);
        existingRequest.setCategory(ExpenseCategory.TRAVEL);
        existingRequest.setAmount(new BigDecimal(300));

        when(expenseRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));

        ExpenseRequestResponseDto fakeResponse = new ExpenseRequestResponseDto();
        when(expenseRequestMapper.toResponseDto(any(ExpenseRequest.class))).thenReturn(fakeResponse);

        expenseRequestService.submit(5L,1L);

        assertEquals(2,existingRequest.getApprovalSteps().size());

    }

    @Test
    void submit_shouldAddHr_whenEducation() {
        ExpenseRequest existingRequest = new ExpenseRequest();
        existingRequest.setId(5L);
        existingRequest.setStatus(RequestStatus.DRAFT);
        existingRequest.setRequester(testUser1);
        existingRequest.setCategory(ExpenseCategory.EDUCATION);
        existingRequest.setAmount(new BigDecimal(100));

        when(expenseRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));

        ExpenseRequestResponseDto fakeResponse = new ExpenseRequestResponseDto();
        when(expenseRequestMapper.toResponseDto(any(ExpenseRequest.class))).thenReturn(fakeResponse);

        expenseRequestService.submit(5L,1L);

        assertEquals(2,existingRequest.getApprovalSteps().size());

    }

    @Test
    void getById_shouldReturnDto_whenRequestExists() {
        ExpenseRequest existingRequest = new ExpenseRequest();
        when(expenseRequestRepository.findById(5L)).thenReturn(Optional.of(existingRequest));
        when(expenseRequestMapper.toResponseDto(existingRequest)).thenReturn(new ExpenseRequestResponseDto());

        ExpenseRequestResponseDto result = expenseRequestService.getById(5L);

        assertNotNull(result);
    }

    @Test
    void getById_shouldThrowException_whenRequestNotFound() {
        when(expenseRequestRepository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(RequestNotFoundException.class, () -> {
            expenseRequestService.getById(5L);
        });
    }

    @Test
    void getMyRequests_shouldReturnDtoList_whenUserExists() {
        when(appUserRepository.findById(1L)).thenReturn(Optional.of(testUser1));
        when(expenseRequestRepository.findByRequester(testUser1)).thenReturn(java.util.List.of(new ExpenseRequest()));
        when(expenseRequestMapper.toResponseDto(any())).thenReturn(new ExpenseRequestResponseDto());

        java.util.List<ExpenseRequestResponseDto> result = expenseRequestService.getMyRequests(1L);

        assertNotNull(result);
        assertFalse(result.isEmpty());
    }

    @Test
    void getMyRequests_shouldThrowException_whenUserNotFound() {
        when(appUserRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> {
            expenseRequestService.getMyRequests(1L);
        });
    }
}