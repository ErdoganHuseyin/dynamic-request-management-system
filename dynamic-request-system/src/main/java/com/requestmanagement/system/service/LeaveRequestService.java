package com.requestmanagement.system.service;

import com.requestmanagement.system.dto.request.LeaveRequestCreateDto;
import com.requestmanagement.system.dto.response.LeaveRequestResponseDto;

import java.util.List;

public interface LeaveRequestService {
LeaveRequestResponseDto createDraft(LeaveRequestCreateDto dto,Long requesterId);
LeaveRequestResponseDto submit(Long requestId,Long requesterId);
LeaveRequestResponseDto getById(Long id);
List<LeaveRequestResponseDto> getMyRequests(Long requesterId);

}
