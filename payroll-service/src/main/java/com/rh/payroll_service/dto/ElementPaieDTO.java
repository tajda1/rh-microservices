package com.rh.payroll_service.dto;

import com.rh.payroll_service.model.ElementPaie;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ElementPaieDTO {
    private Long id;
    private ElementPaie.TypeElement type;
    private String libelle;
    private BigDecimal montant;
    private String description;
}
