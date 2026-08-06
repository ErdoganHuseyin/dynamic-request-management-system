package com.requestmanagement.system.controller;

import com.requestmanagement.system.dto.request.ApprovalActionDto;
import com.requestmanagement.system.dto.request.RejectRequestDto;
import com.requestmanagement.system.dto.response.ApprovalStepResponseDto;
import com.requestmanagement.system.dto.response.PendingApprovalStepResponseDto;
import com.requestmanagement.system.service.ApprovalService;
import com.requestmanagement.system.service.CurrentUserProvider;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/approval-steps")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping("/{id}/approve")
    public ResponseEntity<Void> approve(@PathVariable Long id, @RequestBody ApprovalActionDto dto) {
        // Spring Security entegre edildiğinde approverId, SecurityContextHolder'dan  alınacak.
        Long currentApproverId = currentUserProvider.getCurrentUserId();

        approvalService.approveStep(id, currentApproverId, dto);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<Void> reject(@PathVariable Long id, @Valid @RequestBody RejectRequestDto dto) {
        // Spring Security entegre edildiğinde approverId, SecurityContextHolder'dan alınacak.
        Long currentApproverId = currentUserProvider.getCurrentUserId();
        approvalService.rejectStep(id, currentApproverId, dto);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/pending")
    public ResponseEntity<List<PendingApprovalStepResponseDto>> getPendingSteps() {
        // Spring Security entegre edildiğinde approverId, SecurityContextHolder'dan alınacak.
        Long currentApproverId = currentUserProvider.getCurrentUserId();

        List<PendingApprovalStepResponseDto> pendingSteps = approvalService.getPendingStepsForApprover(currentApproverId);
        return ResponseEntity.ok(pendingSteps);
    }


    @GetMapping("/requests/{requestId}/history")
    public ResponseEntity<List<ApprovalStepResponseDto>> getApprovalHistory(@PathVariable Long requestId) {
        List<ApprovalStepResponseDto> history = approvalService.getApprovalHistory(requestId);
        return ResponseEntity.ok(history);
    }
}