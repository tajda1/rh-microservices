package com.rh.payroll_service.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fiche_paie")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FichePaie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long employeId;

    @Column(nullable = false)
    private Integer mois;

    @Column(nullable = false)
    private Integer annee;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal salaireBase;

    @Column(precision = 10, scale = 2)
    private BigDecimal primes = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal deductions = BigDecimal.ZERO;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal salaireBrut;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal salaireNet;

    @Column(nullable = false)
    private LocalDate datePaiement;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutPaie statut = StatutPaie.EN_ATTENTE;

    @OneToMany(mappedBy = "fichePaie", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ElementPaie> elements = new ArrayList<>();

    @Column(precision = 10, scale = 2)
    private BigDecimal cotisationCNSS = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal cotisationAMO = BigDecimal.ZERO;

    @Column(precision = 10, scale = 2)
    private BigDecimal impotRevenu = BigDecimal.ZERO;

    @Column
    private Integer joursAbsence = 0;

    @Column
    private Integer joursCongeNonPaye = 0;

    public enum StatutPaie {
        EN_ATTENTE,
        VALIDEE,
        PAYEE,
        ANNULEE
    }

    public void addElement(ElementPaie element) {
        elements.add(element);
        element.setFichePaie(this);
    }

    public void removeElement(ElementPaie element) {
        elements.remove(element);
        element.setFichePaie(null);
    }
}
