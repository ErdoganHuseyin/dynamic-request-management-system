package com.requestmanagement.system.controller;

import com.requestmanagement.system.dto.request.EquipmentRequestCreateDto;
import com.requestmanagement.system.dto.response.EquipmentRequestResponseDto;
import com.requestmanagement.system.service.CurrentUserProvider;
import com.requestmanagement.system.service.EquipmentRequestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/equipment-requests")
@RequiredArgsConstructor
public class EquipmentRequestController {
    private final EquipmentRequestService equipmentRequestService;
    private final CurrentUserProvider currentUserProvider;

    @PostMapping
    public ResponseEntity<EquipmentRequestResponseDto> createDraft(@Valid  @RequestBody EquipmentRequestCreateDto dto) {
        Long requesterId = currentUserProvider.getCurrentUserId();
        EquipmentRequestResponseDto result = equipmentRequestService.createDraft(dto, requesterId);
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/{id}/submit")
    public ResponseEntity<EquipmentRequestResponseDto> submit(@PathVariable Long id) {
        Long requesterId = currentUserProvider.getCurrentUserId();
        EquipmentRequestResponseDto result = equipmentRequestService.submit(id,requesterId);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EquipmentRequestResponseDto> getById(@PathVariable Long id) {
        return ResponseEntity.ok(equipmentRequestService.getById(id));
    }
@GetMapping
    public ResponseEntity<List<EquipmentRequestResponseDto>> getMyRequests() {
        Long requesterId = currentUserProvider.getCurrentUserId();
        return ResponseEntity.ok(equipmentRequestService.getMyRequests(requesterId));
    }
}
