package com.rh.employee_service.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@Table(name = "employees")
public class Employee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, length = 20)
    private String matricule;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    private String imageUrl;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String phone;

    private LocalDate dateNaissance;

    @Column(nullable = false)
    private String role;  // Employé, Manager, Chef d'Équipe, Directeur, RH

    @Column(nullable = false, length = 20)
    private String statut;  // Actif, Inactif, Congé

    @Column(nullable = false)
    private Double salary;

    @Column(nullable = false)
    private LocalDate hireDate;

    @Column(nullable = false)
    private Long departmentId;

    @Column(updatable = false)
    private LocalDate createdAt;

    private LocalDate updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDate.now();
        updatedAt = LocalDate.now();
        if (statut == null) {
            statut = "Actif";
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDate.now();
    }
}
