package com.rh.department_service.dto;

import lombok.*;
import java.time.LocalDate;

@Getter @Setter
@NoArgsConstructor @AllArgsConstructor @Builder
@ToString
public class EmployeeDTO {

    private Long id;
    private String matricule;  // Matricule unique de l'employé
    private String firstName;
    private String lastName;
    private String imageUrl;
    private String email;
    private String phone;
    private LocalDate dateNaissance;
    private String role;  // ADMIN / RH / EMPLOYEE
    private String statut;  // Actif, Inactif, Congé
    private Double salary;
    private LocalDate hireDate;
    private Long departmentId;

    // Méthode utilitaire pour obtenir le nom complet
    public String getFullName() {
        return firstName + " " + lastName;
    }
}
