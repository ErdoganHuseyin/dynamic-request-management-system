package com.requestmanagement.system.repository;

import com.requestmanagement.system.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppUserRepository extends JpaRepository<AppUser,Long> {
}
