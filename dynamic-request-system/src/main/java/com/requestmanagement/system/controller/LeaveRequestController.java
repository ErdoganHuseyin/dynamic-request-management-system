package com.requestmanagement.system.controller;

import com.requestmanagement.system.dto.request.LeaveRequestCreateDto;
import com.requestmanagement.system.dto.response.LeaveRequestResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.LeaveRequest;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.service.LeaveRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leave-requests")
@RequiredArgsConstructor
public class LeaveRequestController {
    private final LeaveRequestService leaveRequestService;
    private final AppUserRepository appUserRepository;

    @PostMapping
    public LeaveRequest createDraft(@RequestBody LeaveRequestCreateDto dto, @RequestParam Long requesterId) {
        AppUser requester = appUserRepository.findById(requesterId)
                .orElseThrow(() -> new IllegalArgumentException("Kullanıcı Bulunamadı"));
        return leaveRequestService.createDraft(dto, requester);
    }

    @PostMapping("/{id}/submit")
    public LeaveRequest submit(@PathVariable Long id) {
        return leaveRequestService.submit(id);
    }

    @GetMapping("/{id}")
    public LeaveRequestResponseDto getById(@PathVariable Long id) {
        return leaveRequestService.getById(id);
    }

    @GetMapping
    public List<LeaveRequestResponseDto> getMyRequests(@RequestParam Long requesterId) {
        AppUser requester = appUserRepository.findById(requesterId)
                .orElseThrow(() -> new IllegalArgumentException("Kullanıcı Bulunamadı"));
        return leaveRequestService.getMyRequests(requester);
    }
}
