package com.rh.department_service.dto;

import lombok.*;
import java.time.LocalDateTime;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@ToString
public class DepartmentDTO {

    private Long id;
    private String code;
    private String name;
    private String description;
    private Double budget;
    private Long managerId;
    private String status;
    private String location;
    private String phone;
    private String email;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Champs calculés
    private EmployeeDTO manager;
    private Integer employeeCount;
    private String managerName;  // Nom complet du manager

    // Constructeur pour mapper depuis Department entity
    public DepartmentDTO(Long id, String code, String name, String description, Long managerId) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.description = description;
        this.managerId = managerId;
    }
}
