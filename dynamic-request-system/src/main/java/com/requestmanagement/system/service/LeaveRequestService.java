package com.requestmanagement.system.service;

import com.requestmanagement.system.dto.request.LeaveRequestCreateDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.LeaveRequest;

public interface LeaveRequestService {
LeaveRequest createDraft(LeaveRequestCreateDto dto, AppUser requester);
LeaveRequest submit(Long requestId);

}
