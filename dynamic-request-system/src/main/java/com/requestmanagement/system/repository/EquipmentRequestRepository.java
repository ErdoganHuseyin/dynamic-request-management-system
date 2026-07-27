package com.requestmanagement.system.repository;

import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.EquipmentRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EquipmentRequestRepository extends JpaRepository<EquipmentRequest,Long> {
    List<EquipmentRequest> findByRequester(AppUser requester);
}
