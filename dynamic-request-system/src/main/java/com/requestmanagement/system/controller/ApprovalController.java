package com.requestmanagement.system.controller;

import com.requestmanagement.system.dto.request.ApprovalActionDto;
import com.requestmanagement.system.dto.response.PendingApprovalStepResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ApprovalStep;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.service.ApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/approval-steps")
@RequiredArgsConstructor
public class ApprovalController {
private final ApprovalService approvalService;
private final AppUserRepository appUserRepository;
    @PostMapping("/{id}/approve")
public void approve(@PathVariable Long id, @RequestBody ApprovalActionDto dto, @RequestParam Long approverId){
    AppUser approver = appUserRepository.findById(approverId)
            .orElseThrow(() -> new IllegalArgumentException("Kullanıcı Bulunamadı"));
    approvalService.approveStep(id,approver,dto);
}
    @PostMapping("/{id}/reject")
public void reject(@PathVariable Long id,@RequestBody ApprovalActionDto dto,@RequestParam Long approverId){
        AppUser approver = appUserRepository.findById(approverId)
                .orElseThrow(()-> new IllegalArgumentException("Kullanıcı Bulunamadı"));
        approvalService.rejectStep(id,approver,dto);
}

@GetMapping("/pending")
public List<PendingApprovalStepResponseDto> getPendingSteps(@RequestParam Long approverId){
        AppUser approver = appUserRepository.findById(approverId)
                .orElseThrow(()-> new IllegalArgumentException("Kullanıcı Bulunamadı"));
        return approvalService.getPendingStepsForApprover(approver);
}
}
