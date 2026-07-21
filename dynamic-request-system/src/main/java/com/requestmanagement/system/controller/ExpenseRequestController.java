package com.requestmanagement.system.controller;

import com.requestmanagement.system.dto.request.ExpenseRequestCreateDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.ExpenseRequest;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.service.ExpenseRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/expense-requests")
@RequiredArgsConstructor
public class ExpenseRequestController {
    private final ExpenseRequestService expenseRequestService;
    private final AppUserRepository appUserRepository;

    @PostMapping
    public ExpenseRequest createDraft(@RequestBody ExpenseRequestCreateDto dto, @RequestParam Long requesterId){
        AppUser requester = appUserRepository.findById(requesterId).
                orElseThrow(()-> new IllegalArgumentException("Kullanıcı Bulunamadı"));
        return expenseRequestService.createDraft(dto,requester);
    }
    @PostMapping("/{id}/submit")
    public ExpenseRequest submit (@PathVariable Long id){
        return expenseRequestService.submit(id);
    }
}
