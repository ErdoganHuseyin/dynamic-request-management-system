package com.requestmanagement.system.controller;

import com.requestmanagement.system.dto.request.ApprovalActionDto;
import com.requestmanagement.system.dto.request.RejectRequestDto;
import com.requestmanagement.system.dto.response.PendingApprovalStepResponseDto;
import com.requestmanagement.system.service.ApprovalService;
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

    @PostMapping("/{id}/approve")
public ResponseEntity<Void> approve(@PathVariable Long id, @RequestBody ApprovalActionDto dto, @RequestParam Long approverId){

    approvalService.approveStep(id,approverId,dto);
    return ResponseEntity.ok().build();
}
    @PostMapping("/{id}/reject")
public ResponseEntity<Void> reject(@PathVariable Long id, @Valid  @RequestBody RejectRequestDto dto, @RequestParam Long approverId){

        approvalService.rejectStep(id,approverId,dto);
        return ResponseEntity.ok().build();
    }

@GetMapping("/pending")
public ResponseEntity<List<PendingApprovalStepResponseDto>> getPendingSteps(@RequestParam Long approverId){
      List<PendingApprovalStepResponseDto> pendingSteps = approvalService.getPendingStepsForApprover(approverId);
        return ResponseEntity.ok(pendingSteps);
}
}
