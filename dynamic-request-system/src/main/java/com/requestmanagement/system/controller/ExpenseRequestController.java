package com.requestmanagement.system.controller;

import com.requestmanagement.system.dto.request.ExpenseRequestCreateDto;
import com.requestmanagement.system.dto.response.ExpenseRequestResponseDto;
import com.requestmanagement.system.service.CurrentUserProvider;
import com.requestmanagement.system.service.ExpenseRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/expense-requests")
@RequiredArgsConstructor
public class ExpenseRequestController {
    private final ExpenseRequestService expenseRequestService;
    private final CurrentUserProvider currentUserProvider;


    @PostMapping
    public ResponseEntity<ExpenseRequestResponseDto> createDraft(@Valid @RequestBody ExpenseRequestCreateDto dto) {
        Long requesterId = currentUserProvider.getCurrentUserId();
        ExpenseRequestResponseDto result = expenseRequestService.createDraft(dto, requesterId);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<ExpenseRequestResponseDto> submit(@PathVariable Long id) {
        Long requesterId = currentUserProvider.getCurrentUserId();
        ExpenseRequestResponseDto result = expenseRequestService.submit(id,requesterId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public  ResponseEntity<ExpenseRequestResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(expenseRequestService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<ExpenseRequestResponseDto>> getMyRequests() {
        Long requesterId = currentUserProvider.getCurrentUserId();
        return ResponseEntity.ok(expenseRequestService.getMyRequests(requesterId));
    }


}
