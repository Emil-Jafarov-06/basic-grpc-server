package com.example.grpcdemo.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntityEmployee {

    @Id @GeneratedValue
    private Long id;
    private String name;
    private Double salary;

    @ManyToOne(fetch = FetchType.LAZY, cascade = CascadeType.PERSIST)
    @JoinColumn(name = "department_id")
    private EntityDepartment department;

    private String address;
    private boolean active;
    private byte[] profilePic;

}
