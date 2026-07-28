package com.requestmanagement.system.repository;

import com.requestmanagement.system.entity.AppUser;
import com.requestmanagement.system.entity.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppUserRepository extends JpaRepository<AppUser,Long> {
    List<AppUser> findByRolesName(RoleName roleName);
}
