package com.rh.payroll_service.dto;

import com.rh.payroll_service.model.FichePaie;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FichePaieDTO {
    private Long id;
    private Long employeId;
    private String employeNom;
    private String employePrenom;
    private Integer mois;
    private Integer annee;
    private BigDecimal salaireBase;
    private BigDecimal primes;
    private BigDecimal deductions;
    private BigDecimal salaireBrut;
    private BigDecimal salaireNet;
    private LocalDate datePaiement;
    private FichePaie.StatutPaie statut;
    private List<ElementPaieDTO> elements;
    private BigDecimal cotisationCNSS;
    private BigDecimal cotisationAMO;
    private BigDecimal impotRevenu;
    private Integer joursAbsence;
    private Integer joursCongeNonPaye;
}
