package com.rh.payroll_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "element_paie")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ElementPaie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fiche_paie_id", nullable = false)
    private FichePaie fichePaie;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeElement type;

    @Column(nullable = false)
    private String libelle;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal montant;

    @Column(length = 500)
    private String description;

    public enum TypeElement {
        PRIME,
        INDEMNITE,
        RETENUE,
        AVANTAGE
    }
}
