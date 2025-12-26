package com.rh.payroll_service.service;

import com.rh.payroll_service.model.ElementVariable;
import com.rh.payroll_service.repository.ElementVariableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ElementVariableService {

    private final ElementVariableRepository repository;

    @Transactional
    public ElementVariable ajouterVariable(ElementVariable variable) {
        log.info("Ajout d'une variable de paie pour l'employé {} : {} ({})",
                variable.getEmployeId(), variable.getLibelle(), variable.getMontant());
        return repository.save(variable);
    }

    @Transactional
    @SuppressWarnings("null")
    public void supprimerVariable(Long id) {
        log.info("Suppression de la variable de paie {}", id);
        repository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<ElementVariable> getVariables(Long employeId, Integer mois, Integer annee) {
        return repository.findByEmployeIdAndMoisAndAnnee(employeId, mois, annee);
    }
}
