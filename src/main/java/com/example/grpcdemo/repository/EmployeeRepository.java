package com.example.grpcdemo.repository;

import com.example.grpcdemo.model.EntityEmployee;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmployeeRepository extends JpaRepository<EntityEmployee, Long> {
}
