package com.rh.leave_service.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeDTO {
    private Long id;
    
    @JsonProperty("firstName")
    private String prenom;
    
    @JsonProperty("lastName")
    private String nom;
    
    private String email;
    private String matricule;
    
    @JsonProperty("phone")
    private String telephone;
    
    @JsonProperty("hireDate")
    private String dateEmbauche;
    
    @JsonProperty("departmentId")
    private Long departmentId;
}
