package com.requestmanagement.system.service;

import com.requestmanagement.system.dto.request.ExpenseRequestCreateDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ExpenseRequest;

public interface ExpenseRequestService {
    ExpenseRequest createDraft(ExpenseRequestCreateDto dto, AppUser requester);
    ExpenseRequest submit(Long requestId);
}
