package com.requestmanagement.system.controller;

import com.requestmanagement.system.dto.request.LeaveRequestCreateDto;
import com.requestmanagement.system.dto.response.LeaveRequestResponseDto;
import com.requestmanagement.system.service.CurrentUserProvider;
import com.requestmanagement.system.service.LeaveRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leave-requests")
@RequiredArgsConstructor
public class LeaveRequestController {
    private final LeaveRequestService leaveRequestService;
    private  final CurrentUserProvider currentUserProvider;

    @PostMapping


    public ResponseEntity<LeaveRequestResponseDto> createDraft(@Valid  @RequestBody LeaveRequestCreateDto dto) {
        Long requesterId = currentUserProvider.getCurrentUserId();
        LeaveRequestResponseDto result = leaveRequestService.createDraft(dto, requesterId);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<LeaveRequestResponseDto> submit(@PathVariable Long id) {
        Long requesterId = currentUserProvider.getCurrentUserId();
        LeaveRequestResponseDto result = leaveRequestService.submit(id,requesterId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<LeaveRequestResponseDto> getById(@PathVariable Long id) {

        return ResponseEntity.ok(leaveRequestService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<LeaveRequestResponseDto>> getMyRequests() {
        Long requesterId = currentUserProvider.getCurrentUserId();
        return ResponseEntity.ok(leaveRequestService.getMyRequests(requesterId));
    }
}
