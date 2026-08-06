package com.requestmanagement.system.controller;

import com.requestmanagement.system.dto.request.ApprovalActionDto;
import com.requestmanagement.system.dto.request.RejectRequestDto;
import com.requestmanagement.system.service.ApprovalService;
import com.requestmanagement.system.service.CurrentUserProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class ApprovalControllerTest {

    @Mock private ApprovalService approvalService;
    @Mock private CurrentUserProvider currentUserProvider;

    @InjectMocks private ApprovalController approvalController;

    private Validator validator;

    private static final Long MOCK_USER_ID = 42L;

    @BeforeEach
    void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
        when(currentUserProvider.getCurrentUserId()).thenReturn(MOCK_USER_ID);
    }



    @Test
    void rejectDto_shouldFailValidation_whenCommentIsBlank() {
        RejectRequestDto dto = new RejectRequestDto("   ");
        Set<ConstraintViolation<RejectRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "Blank comment @NotBlank tarafından yakalanmalı");
    }

    @Test
    void rejectDto_shouldFailValidation_whenCommentIsNull() {
        RejectRequestDto dto = new RejectRequestDto(null);
        Set<ConstraintViolation<RejectRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "Null comment @NotBlank tarafından yakalanmalı");
    }

    @Test
    void rejectDto_shouldFailValidation_whenCommentIsEmpty() {
        RejectRequestDto dto = new RejectRequestDto("");
        Set<ConstraintViolation<RejectRequestDto>> violations = validator.validate(dto);
        assertFalse(violations.isEmpty(), "Empty comment @NotBlank tarafından yakalanmalı");
    }

    @Test
    void rejectDto_shouldPassValidation_whenCommentIsValid() {
        RejectRequestDto dto = new RejectRequestDto("Geçerli açıklama");
        Set<ConstraintViolation<RejectRequestDto>> violations = validator.validate(dto);
        assertTrue(violations.isEmpty(), "Geçerli comment validation'ı geçmeli");
    }


    @Test
    void reject_shouldCallServiceAndReturnOk() {
        Long stepId = 1L;
        RejectRequestDto dto = new RejectRequestDto("Açıklama uygun değil.");

        ResponseEntity<Void> response = approvalController.reject(stepId, dto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(approvalService).rejectStep(eq(stepId), eq(MOCK_USER_ID), eq(dto));
    }

    @Test
    void approve_shouldCallServiceWithCurrentUserId() {
        Long stepId = 7L;
        ApprovalActionDto dto = new ApprovalActionDto("Tamam");

        ResponseEntity<Void> response = approvalController.approve(stepId, dto);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(approvalService).approveStep(eq(stepId), eq(MOCK_USER_ID), eq(dto));
    }

    @Test
    void getPendingSteps_shouldUseCurrentUserId() {
        when(approvalService.getPendingStepsForApprover(MOCK_USER_ID))
                .thenReturn(java.util.List.of());

        ResponseEntity<?> response = approvalController.getPendingSteps();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        verify(approvalService).getPendingStepsForApprover(MOCK_USER_ID);
    }


    @Test
    void methodArgumentNotValidException_canBeConstructed_forHandlerTest() {
        BeanPropertyBindingResult br = new BeanPropertyBindingResult(new Object(), "target");
        br.addError(new FieldError("target", "comment", "must not be blank"));
        MethodArgumentNotValidException ex = new MethodArgumentNotValidException(null, br);
        assertEquals(1, ex.getBindingResult().getFieldErrorCount());
    }
}
