package com.rh.department_service.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "departments")
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 10)
    private String code;  // Code unique (RH, IT, FIN, etc.)

    @Column(nullable = false)
    private String name;

    @Column(length = 500)
    private String description;

    @Column
    private Double budget;  // Budget alloué au département

    // Référence au manager (employeeId dans Employee-Service)
    @Column(name = "manager_id")
    private Long managerId;

    @Column(nullable = false, length = 20)
    @Builder.Default
    private String status = "Actif";  // Actif ou Inactif

    @Column
    private String location;  // Localisation physique

    @Column
    private String phone;  // Téléphone du département

    @Column
    private String email;  // Email du département

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Nombre d'employés calculé dynamiquement via Employee-Service
    @Transient
    private Integer employeeCount;

    // Manager info (optionnel, rempli via Feign)
    @Transient
    private Object manager;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (status == null) {
            status = "Actif";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
