package com.requestmanagement.system.repository;

import com.requestmanagement.system.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department,Long> {
}
