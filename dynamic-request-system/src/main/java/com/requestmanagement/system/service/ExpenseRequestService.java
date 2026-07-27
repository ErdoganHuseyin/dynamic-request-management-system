package com.requestmanagement.system.service;

import com.requestmanagement.system.dto.request.ExpenseRequestCreateDto;
import com.requestmanagement.system.dto.response.ExpenseRequestResponseDto;

import java.util.List;

public interface ExpenseRequestService {
    ExpenseRequestResponseDto createDraft(ExpenseRequestCreateDto dto, Long requesterId);
    ExpenseRequestResponseDto submit(Long requestId,Long requesterId);
    ExpenseRequestResponseDto getById(Long id);
    List<ExpenseRequestResponseDto> getMyRequests(Long requesterId);
}
