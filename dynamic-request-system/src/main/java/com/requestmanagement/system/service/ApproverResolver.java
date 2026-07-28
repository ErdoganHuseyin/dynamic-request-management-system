package com.requestmanagement.system.service;

import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.enums.RoleName;
import com.requestmanagement.system.exception.UserNotFoundException;
import com.requestmanagement.system.repository.AppUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ApproverResolver {
    private final AppUserRepository appUserRepository;

    public AppUser resolveApprover(AppUser requester, RoleName requiredRole){
        return appUserRepository.findByRolesName(requiredRole).stream()
                .filter(user-> !user.getId().equals(requester.getId()))
                .findFirst()
                .orElseThrow(()-> new UserNotFoundException(requiredRole + "rolüne sahip atanabilecek onaycı bulunamadı."));
    }



}
