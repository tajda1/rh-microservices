package com.rh.leave_service.resilience;

import com.rh.leave_service.client.EmployeeClient;
import com.rh.leave_service.dto.EmployeeDTO;
import com.rh.leave_service.service.EmployeeIntegrationService;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Tests manuels pour vérifier le comportement de Resilience4j
 * Ces tests simulent des défaillances du service employee-service
 */
@SpringBootTest
@Slf4j
public class ResilienceManualTest {

    @Autowired
    private EmployeeIntegrationService employeeIntegrationService;

    @Autowired
    private CircuitBreakerRegistry circuitBreakerRegistry;

    @MockBean
    private EmployeeClient employeeClient;

    private CircuitBreaker circuitBreaker;

    @BeforeEach
    void setUp() {
        circuitBreaker = circuitBreakerRegistry.circuitBreaker("employee-service");
        circuitBreaker.reset(); // Reset circuit breaker state before each test
        log.info("Circuit Breaker reset - State: {}", circuitBreaker.getState());
    }

    /**
     * Test 1: Vérifier que le service fonctionne normalement
     */
    @Test
    void test1_NormalBehavior_ShouldSucceed() {
        log.info("=== TEST 1: Comportement Normal ===");
        
        // Arrange
        EmployeeDTO mockEmployee = createMockEmployee(1L, "Jean", "Dupont");
        when(employeeClient.getEmployeeById(1L)).thenReturn(mockEmployee);

        // Act
        EmployeeDTO result = employeeIntegrationService.getEmployeeById(1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getPrenom()).isEqualTo("Jean");
        assertThat(result.getNom()).isEqualTo("Dupont");
        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.CLOSED);
        
        log.info("✓ Test réussi - Circuit Breaker State: {}", circuitBreaker.getState());
        log.info("✓ Metrics: {}", circuitBreaker.getMetrics());
    }

    /**
     * Test 2: Vérifier le mécanisme de Retry
     * Note: Le retry ne fonctionne que pour certaines exceptions configurées
     * Dans ce test, on vérifie que le fallback est utilisé après échec
     */
    @Test
    void test2_RetryMechanism_ShouldUseFallback() {
        log.info("=== TEST 2: Mécanisme de Retry et Fallback ===");
        
        // Arrange - Always fail to trigger fallback
        when(employeeClient.getEmployeeById(2L))
                .thenThrow(new RuntimeException("Service temporairement indisponible"));

        // Act
        EmployeeDTO result = employeeIntegrationService.getEmployeeById(2L);

        // Assert - Fallback should be used
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(2L);
        assertThat(result.getPrenom()).isEqualTo("Employé"); // Fallback data
        assertThat(result.getNom()).isEqualTo("Inconnu"); // Fallback data
        
        log.info("✓ Test réussi - Fallback utilisé après échec");
        log.info("✓ Circuit Breaker State: {}", circuitBreaker.getState());
    }

    /**
     * Test 3: Vérifier le Fallback après échec des retries
     */
    @Test
    void test3_FallbackMechanism_ShouldUseFallback() {
        log.info("=== TEST 3: Mécanisme de Fallback ===");
        
        // Arrange - Always fail
        when(employeeClient.getEmployeeById(3L))
                .thenThrow(new RuntimeException("Service indisponible"));

        // Act
        EmployeeDTO result = employeeIntegrationService.getEmployeeById(3L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(3L);
        assertThat(result.getPrenom()).isEqualTo("Employé");
        assertThat(result.getNom()).isEqualTo("Inconnu");
        
        log.info("✓ Test réussi - Fallback utilisé");
        log.info("✓ Employé fallback: {} {}", result.getPrenom(), result.getNom());
    }

    /**
     * Test 4: Vérifier l'ouverture du Circuit Breaker après plusieurs échecs
     */
    @Test
    void test4_CircuitBreakerOpens_AfterMultipleFailures() {
        log.info("=== TEST 4: Ouverture du Circuit Breaker ===");
        
        // Arrange - Always fail
        when(employeeClient.getEmployeeById(anyLong()))
                .thenThrow(new RuntimeException("Service indisponible"));

        // Act - Trigger multiple failures (need 5 calls minimum based on config)
        for (int i = 1; i <= 6; i++) {
            try {
                employeeIntegrationService.getEmployeeById((long) i);
                log.info("Appel {} - Fallback utilisé", i);
            } catch (Exception e) {
                log.error("Appel {} - Erreur: {}", i, e.getMessage());
            }
        }

        // Assert
        CircuitBreaker.State state = circuitBreaker.getState();
        log.info("Circuit Breaker State après 6 échecs: {}", state);
        log.info("Metrics: {}", circuitBreaker.getMetrics());
        
        // Le circuit breaker devrait être OPEN ou HALF_OPEN
        assertThat(state).isIn(CircuitBreaker.State.OPEN, CircuitBreaker.State.HALF_OPEN);
        
        log.info("✓ Test réussi - Circuit Breaker ouvert après échecs multiples");
    }

    /**
     * Test 5: Vérifier que les appels sont bloqués quand le circuit est ouvert
     */
    @Test
    void test5_CallsBlocked_WhenCircuitOpen() {
        log.info("=== TEST 5: Appels bloqués avec Circuit Ouvert ===");
        
        // Arrange - Force circuit to open
        circuitBreaker.transitionToOpenState();
        log.info("Circuit Breaker forcé à OPEN");

        // Act
        EmployeeDTO result = employeeIntegrationService.getEmployeeById(5L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.getPrenom()).isEqualTo("Employé"); // Fallback
        assertThat(circuitBreaker.getState()).isEqualTo(CircuitBreaker.State.OPEN);
        
        // Le client ne devrait PAS être appelé car le circuit est ouvert
        verify(employeeClient, never()).getEmployeeById(5L);
        
        log.info("✓ Test réussi - Appels bloqués, fallback utilisé directement");
    }

    /**
     * Test 6: Vérifier les métriques du Circuit Breaker
     */
    @Test
    void test6_CircuitBreakerMetrics_ShouldBeTracked() {
        log.info("=== TEST 6: Métriques du Circuit Breaker ===");
        
        // Arrange
        EmployeeDTO mockEmployee = createMockEmployee(6L, "Pierre", "Durand");
        when(employeeClient.getEmployeeById(6L))
                .thenReturn(mockEmployee)
                .thenThrow(new RuntimeException("Erreur"))
                .thenReturn(mockEmployee);

        // Act - Mix of success and failure
        employeeIntegrationService.getEmployeeById(6L); // Success
        try {
            employeeIntegrationService.getEmployeeById(6L); // Failure
        } catch (Exception ignored) {}
        employeeIntegrationService.getEmployeeById(6L); // Success

        // Assert
        CircuitBreaker.Metrics metrics = circuitBreaker.getMetrics();
        log.info("Nombre d'appels: {}", metrics.getNumberOfSuccessfulCalls() + 
                metrics.getNumberOfFailedCalls());
        log.info("Appels réussis: {}", metrics.getNumberOfSuccessfulCalls());
        log.info("Appels échoués: {}", metrics.getNumberOfFailedCalls());
        log.info("Taux d'échec: {}%", metrics.getFailureRate());
        
        assertThat(metrics.getNumberOfSuccessfulCalls()).isGreaterThan(0);
        
        log.info("✓ Test réussi - Métriques collectées");
    }

    // Helper method
    private EmployeeDTO createMockEmployee(Long id, String prenom, String nom) {
        EmployeeDTO employee = new EmployeeDTO();
        employee.setId(id);
        employee.setPrenom(prenom);
        employee.setNom(nom);
        employee.setEmail(prenom.toLowerCase() + "." + nom.toLowerCase() + "@company.com");
        return employee;
    }
}
