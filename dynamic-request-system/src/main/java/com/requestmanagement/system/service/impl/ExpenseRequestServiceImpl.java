package com.requestmanagement.system.service.impl;

import com.requestmanagement.system.dto.request.ExpenseRequestCreateDto;
import com.requestmanagement.system.dto.response.ExpenseRequestResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ExpenseRequest;
import com.requestmanagement.system.entity.enums.RequestStatus;
import com.requestmanagement.system.exception.InvalidRequestStateException;
import com.requestmanagement.system.exception.RequestNotFoundException;
import com.requestmanagement.system.exception.UnauthorizedRequestException;
import com.requestmanagement.system.exception.UserNotFoundException;
import com.requestmanagement.system.exception.*;
import com.requestmanagement.system.mapper.ExpenseRequestMapper;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.repository.ExpenseRequestRepository;
import com.requestmanagement.system.service.ExpenseRequestService;
import com.requestmanagement.system.service.RequestSubmissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ExpenseRequestServiceImpl implements ExpenseRequestService {

    private final ExpenseRequestRepository expenseRequestRepository;
    private final AppUserRepository appUserRepository;
    private final ExpenseRequestMapper expenseRequestMapper;
    private final RequestSubmissionService requestSubmissionService;

    @Override
    public ExpenseRequestResponseDto createDraft(ExpenseRequestCreateDto dto, Long requesterId) {
        AppUser requester = appUserRepository.findById(requesterId)
                .orElseThrow(() -> new UserNotFoundException("Kullanıcı bulunamadı: " + requesterId));

        ExpenseRequest request = new ExpenseRequest();
        request.setRequester(requester);
        request.setCategory(dto.getCategory());
        request.setAmount(dto.getAmount());
        request.setReceiptDate(dto.getReceiptDate());
        request.setInvoiceNumber(dto.getInvoiceNumber());
        request.setDescription(dto.getDescription());
        request.setStatus(RequestStatus.DRAFT);

        ExpenseRequest saved = expenseRequestRepository.save(request);
        return expenseRequestMapper.toResponseDto(saved);
    }



    @Override
    @Transactional
    public ExpenseRequestResponseDto submit(Long requestId, Long requesterId) {
        ExpenseRequest request = expenseRequestRepository.findById(requestId)
                .orElseThrow(() -> new RequestNotFoundException("Talep bulunamadı: " + requestId));

        if (!request.getRequester().getId().equals(requesterId)) {
            throw new UnauthorizedRequestException("Bu talebi submit etme yetkiniz yok");
        }

        if (request.getStatus() != RequestStatus.DRAFT) {
            throw new InvalidRequestStateException("Sadece taslak durumundaki talepler gönderilebilir");
        }


        requestSubmissionService.submitRequest(request);

        request.setSubmittedAt(LocalDateTime.now());
        return expenseRequestMapper.toResponseDto(request);
    }

    @Override
    @Transactional(readOnly = true)
    public ExpenseRequestResponseDto getById(Long id) {
        ExpenseRequest request = expenseRequestRepository.findById(id).
                orElseThrow(() -> new RequestNotFoundException("Talep bulunamadı: " + id));
        return expenseRequestMapper.toResponseDto(request);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExpenseRequestResponseDto> getMyRequests(Long requesterId) {
        AppUser requester = appUserRepository.findById(requesterId)
                .orElseThrow(() -> new UserNotFoundException("Kullanıcı bulunamadı: " + requesterId));

        return expenseRequestRepository.findByRequester(requester).stream()
                .map(request -> this.expenseRequestMapper.toResponseDto(request)).toList();
    }
}