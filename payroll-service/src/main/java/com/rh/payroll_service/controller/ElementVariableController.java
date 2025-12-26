package com.rh.payroll_service.controller;

import com.rh.payroll_service.model.ElementVariable;
import com.rh.payroll_service.service.ElementVariableService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/paie/variables")
@RequiredArgsConstructor
public class ElementVariableController {

    private final ElementVariableService service;

    @PostMapping
    public ResponseEntity<ElementVariable> ajouterVariable(@RequestBody ElementVariable variable) {
        return ResponseEntity.ok(service.ajouterVariable(variable));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerVariable(@PathVariable Long id) {
        service.supprimerVariable(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{employeId}/{mois}/{annee}")
    public ResponseEntity<List<ElementVariable>> getVariables(
            @PathVariable Long employeId,
            @PathVariable Integer mois,
            @PathVariable Integer annee) {
        return ResponseEntity.ok(service.getVariables(employeId, mois, annee));
    }
}
