package com.requestmanagement.system.controller;

import com.requestmanagement.system.dto.request.EquipmentRequestCreateDto;
import com.requestmanagement.system.dto.response.EquipmentRequestResponseDto;
import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.EquipmentRequest;
import com.requestmanagement.system.repository.AppUserRepository;
import com.requestmanagement.system.service.EquipmentRequestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment-requests")
@RequiredArgsConstructor
public class EquipmentRequestController {
    private final EquipmentRequestService equipmentRequestService;
    private final AppUserRepository appUserRepository;

    @PostMapping
    public EquipmentRequest createDraft(@RequestBody EquipmentRequestCreateDto dto, @RequestParam Long requesterId) {
        AppUser requester = appUserRepository.findById(requesterId)
                .orElseThrow(() -> new IllegalArgumentException("Kullanıcı Bulunamadı"));
        return equipmentRequestService.createDraft(dto, requester);
    }

    @PostMapping("/{id}/submit")
    public EquipmentRequest submit(@PathVariable Long id) {
        return equipmentRequestService.submit(id);
    }

    @GetMapping("/{id}")
    public EquipmentRequestResponseDto getById(@PathVariable Long id) {
        return equipmentRequestService.getById(id);
    }
@GetMapping
    public List<EquipmentRequestResponseDto> getMyRequests(@RequestParam Long requesterId) {
        AppUser requester = appUserRepository.findById(requesterId)
                .orElseThrow(() -> new IllegalArgumentException("Kullanıcı Bulunamadı"));
        return equipmentRequestService.getMyRequests(requester);
    }
}
