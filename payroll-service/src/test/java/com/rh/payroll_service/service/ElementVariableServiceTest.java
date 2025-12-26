package com.rh.payroll_service.service;

import com.rh.payroll_service.model.ElementVariable;
import com.rh.payroll_service.model.ElementVariable.TypeVariable;
import com.rh.payroll_service.repository.ElementVariableRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ElementVariableServiceTest {

    @Mock
    private ElementVariableRepository repository;

    @InjectMocks
    private ElementVariableService service;

    @Test
    void ajouterVariable_ShouldSaveAndReturnVariable() {
        // Given
        ElementVariable variable = new ElementVariable();
        variable.setEmployeId(1L);
        variable.setMois(1);
        variable.setAnnee(2024);
        variable.setType(TypeVariable.PRIME);
        variable.setMontant(new BigDecimal("1000.00"));
        variable.setLibelle("Prime de rendement");

        when(repository.save(variable)).thenReturn(variable);

        // When
        ElementVariable result = service.ajouterVariable(variable);

        // Then
        assertNotNull(result);
        assertEquals(variable.getLibelle(), result.getLibelle());
        verify(repository, times(1)).save(variable);
    }

    @Test
    void supprimerVariable_ShouldDeleteById() {
        // Given
        Long id = 1L;

        // When
        service.supprimerVariable(id);

        // Then
        verify(repository, times(1)).deleteById(id);
    }

    @Test
    void getVariables_ShouldReturnListOfVariables() {
        // Given
        Long employeId = 1L;
        Integer mois = 1;
        Integer annee = 2024;

        ElementVariable v1 = new ElementVariable();
        v1.setLibelle("Prime");
        ElementVariable v2 = new ElementVariable();
        v2.setLibelle("Retenue");

        when(repository.findByEmployeIdAndMoisAndAnnee(employeId, mois, annee))
                .thenReturn(Arrays.asList(v1, v2));

        // When
        List<ElementVariable> result = service.getVariables(employeId, mois, annee);

        // Then
        assertEquals(2, result.size());
        verify(repository, times(1)).findByEmployeIdAndMoisAndAnnee(employeId, mois, annee);
    }
}
