package com.requestmanagement.system.service;

import com.requestmanagement.system.dto.request.ExpenseRequestCreateDto;
import com.requestmanagement.system.dto.response.ExpenseRequestResponseDto;
import com.requestmanagement.system.dto.response.LeaveRequestResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ExpenseRequest;

import java.util.List;

public interface ExpenseRequestService {
    ExpenseRequest createDraft(ExpenseRequestCreateDto dto, AppUser requester);
    ExpenseRequest submit(Long requestId);
    ExpenseRequestResponseDto getById(Long id);
    List<ExpenseRequestResponseDto> getMyRequests(AppUser requester);
}
