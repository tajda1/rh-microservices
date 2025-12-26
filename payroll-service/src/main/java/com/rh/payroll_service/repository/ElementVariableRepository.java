package com.rh.payroll_service.repository;

import com.rh.payroll_service.model.ElementVariable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ElementVariableRepository extends JpaRepository<ElementVariable, Long> {
    List<ElementVariable> findByEmployeIdAndMoisAndAnnee(Long employeId, Integer mois, Integer annee);
}
