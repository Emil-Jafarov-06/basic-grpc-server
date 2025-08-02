package com.example.grpcdemo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityDepartment {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;

    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.PERSIST)
    private List<EntityEmployee> entityEmployees;

    public void addEmployee(EntityEmployee newEmployee) {
        entityEmployees.add(newEmployee);
        newEmployee.setDepartment(this);
    }
}
