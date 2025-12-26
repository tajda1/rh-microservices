package com.rh.leave_service.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "leave_balances", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"employee_id", "year"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @NotNull
    @Column(name = "year", nullable = false)
    private Integer year;

    @NotNull
    @Column(name = "allocated_days", nullable = false)
    @Builder.Default
    private Integer allocatedDays = 25;

    @NotNull
    @Column(name = "used_days", nullable = false)
    @Builder.Default
    private Integer usedDays = 0;

    @Column(name = "remaining_days")
    private Integer remainingDays;

    // Répartition par type de congé
    @Column(name = "conges_payes_used")
    @Builder.Default
    private Integer congesPayesUsed = 0;

    @Column(name = "conge_maladie_used")
    @Builder.Default
    private Integer congeMaladieUsed = 0;

    @Column(name = "conge_maternite_used")
    @Builder.Default
    private Integer congeMaterniteUsed = 0;

    @Column(name = "conge_paternite_used")
    @Builder.Default
    private Integer congePaterniteUsed = 0;

    @Column(name = "conge_personnel_used")
    @Builder.Default
    private Integer congePersonnelUsed = 0;

    @Column(name = "formation_used")
    @Builder.Default
    private Integer formationUsed = 0;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        calculateRemainingDays();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        calculateRemainingDays();
    }

    public void calculateRemainingDays() {
        this.remainingDays = this.allocatedDays - this.usedDays;
    }
}
