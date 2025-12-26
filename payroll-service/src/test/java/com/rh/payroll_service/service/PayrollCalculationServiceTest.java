package com.rh.payroll_service.service;

import com.rh.payroll_service.client.EmployeeClient;
import com.rh.payroll_service.client.LeaveClient;
import com.rh.payroll_service.config.PayrollConfig;
import com.rh.payroll_service.dto.EmployeeDTO;

import com.rh.payroll_service.model.FichePaie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PayrollCalculationServiceTest {

    @Mock
    private EmployeeClient employeeClient;

    @Mock
    private LeaveClient leaveClient;

    @Mock
    private PayrollConfig payrollConfig;

    @InjectMocks
    private PayrollCalculationService payrollCalculationService;

    private EmployeeDTO employeeDTO;

    @BeforeEach
    void setUp() {
        employeeDTO = new EmployeeDTO();
        employeeDTO.setId(1L);
        employeeDTO.setLastName("Doe");
        employeeDTO.setFirstName("John");
        employeeDTO.setSalary(new BigDecimal("10000.00"));
        employeeDTO.setStatut("ACTIF");

        // Configuration des taux
        when(payrollConfig.getCnssRate()).thenReturn(new BigDecimal("0.0448"));
        when(payrollConfig.getAmoRate()).thenReturn(new BigDecimal("0.0226"));
        when(payrollConfig.getIrBareme1()).thenReturn(new BigDecimal("30000"));
        when(payrollConfig.getIrBareme2()).thenReturn(new BigDecimal("50000"));
        when(payrollConfig.getIrBareme3()).thenReturn(new BigDecimal("60000"));
        when(payrollConfig.getIrBareme4()).thenReturn(new BigDecimal("80000"));
        when(payrollConfig.getIrBareme5()).thenReturn(new BigDecimal("180000"));
        when(payrollConfig.getIrTaux1()).thenReturn(new BigDecimal("0.00"));
        when(payrollConfig.getIrTaux2()).thenReturn(new BigDecimal("0.10"));
        when(payrollConfig.getIrTaux3()).thenReturn(new BigDecimal("0.20"));
        when(payrollConfig.getIrTaux4()).thenReturn(new BigDecimal("0.30"));
        when(payrollConfig.getIrTaux5()).thenReturn(new BigDecimal("0.34"));
        when(payrollConfig.getIrTaux6()).thenReturn(new BigDecimal("0.38"));
    }

    @Test
    void testCalculerPaie_SansAbsence() {
        // Given
        when(employeeClient.getEmployeeById(1L)).thenReturn(employeeDTO);
        when(leaveClient.getLeavesByPeriod(anyLong(), anyInt(), anyInt()))
                .thenReturn(Collections.emptyList());

        // When
        FichePaie fichePaie = payrollCalculationService.calculerPaie(1L, 1, 2024);

        // Then
        assertNotNull(fichePaie);
        assertEquals(1L, fichePaie.getEmployeId());
        assertEquals(1, fichePaie.getMois());
        assertEquals(2024, fichePaie.getAnnee());
        assertEquals(new BigDecimal("10000.00"), fichePaie.getSalaireBase());
        assertTrue(fichePaie.getSalaireNet().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(fichePaie.getSalaireBrut().compareTo(fichePaie.getSalaireNet()) > 0);
    }

    @Test
    void testCalculerPaie_AvecCotisations() {
        // Given
        when(employeeClient.getEmployeeById(1L)).thenReturn(employeeDTO);
        when(leaveClient.getLeavesByPeriod(anyLong(), anyInt(), anyInt()))
                .thenReturn(Collections.emptyList());

        // When
        FichePaie fichePaie = payrollCalculationService.calculerPaie(1L, 1, 2024);

        // Then
        assertNotNull(fichePaie.getCotisationCNSS());
        assertNotNull(fichePaie.getCotisationAMO());
        assertTrue(fichePaie.getCotisationCNSS().compareTo(BigDecimal.ZERO) > 0);
        assertTrue(fichePaie.getCotisationAMO().compareTo(BigDecimal.ZERO) > 0);
    }

    @Mock
    private com.rh.payroll_service.repository.ElementVariableRepository elementVariableRepository;

    @Test
    void testCalculerPaie_AvecVariables() {
        // Given
        when(employeeClient.getEmployeeById(1L)).thenReturn(employeeDTO);
        when(leaveClient.getLeavesByPeriod(anyLong(), anyInt(), anyInt()))
                .thenReturn(Collections.emptyList());

        com.rh.payroll_service.model.ElementVariable prime = new com.rh.payroll_service.model.ElementVariable();
        prime.setType(com.rh.payroll_service.model.ElementVariable.TypeVariable.PRIME);
        prime.setMontant(new BigDecimal("500.00"));

        com.rh.payroll_service.model.ElementVariable retenue = new com.rh.payroll_service.model.ElementVariable();
        retenue.setType(com.rh.payroll_service.model.ElementVariable.TypeVariable.RETENUE);
        retenue.setMontant(new BigDecimal("200.00"));

        when(elementVariableRepository.findByEmployeIdAndMoisAndAnnee(anyLong(), anyInt(), anyInt()))
                .thenReturn(java.util.Arrays.asList(prime, retenue));

        // When
        FichePaie fichePaie = payrollCalculationService.calculerPaie(1L, 1, 2024);

        // Then
        assertNotNull(fichePaie);
        assertEquals(new BigDecimal("500.00"), fichePaie.getPrimes());
        // Note: Deductions might include other things, so we check if it's at least the
        // variable amount
        assertTrue(fichePaie.getDeductions().compareTo(new BigDecimal("200.00")) >= 0);
    }
}
