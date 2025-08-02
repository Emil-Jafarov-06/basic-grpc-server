package com.example.grpcdemo.repository;

import com.example.grpcdemo.model.EntityDepartment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<EntityDepartment, Long> {
}
